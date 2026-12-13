package com.example.paypulse.seed;

import com.example.paypulse.model.UserStatus;
import org.springframework.jdbc.core.JdbcOperations;

import java.util.List;
import java.util.Map;

public final class SeedUserReset {

    private static final String FIND_USER = """
            SELECT id_user
            FROM app_user
            WHERE lower(email) = lower(?)
            ORDER BY deleted_at IS NULL DESC, deleted_at DESC NULLS LAST, id_user DESC
            LIMIT 1
            """;

    private static final String RESTORE_USER = """
            UPDATE app_user
            SET id_organisation = ?, first_name = ?, last_name = ?, email = ?, phone = ?, role = ?, status = ?,
                password_hash = ?, failed_login_count = 0, locked_until = NULL, deleted_at = NULL,
                is_active = ?, totp_enabled = false, totp_secret = NULL, is_first_login = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id_user = ?
            """;

    private static final String CREATE_USER = """
            INSERT INTO app_user (id_organisation, first_name, last_name, email, phone, role, status,
                                  password_hash, is_active, is_first_login)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id_user
            """;

    private final JdbcOperations jdbc;

    public SeedUserReset(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    public int restore(String passwordHash) {
        int restored = 0;
        for (Map<String, Object> organisation : jdbc.queryForList(
                "SELECT id_organisation, name FROM organisation ORDER BY id_organisation")) {
            long organisationId = ((Number) organisation.get("id_organisation")).longValue();
            String slug = SeedUsers.organisationSlug((String) organisation.get("name"));
            if (hasSeedUsers(slug)) {
                for (SeedUsers.SeedUser seedUser : SeedUsers.ALL) {
                    restoreUser(organisationId, seedUser, seedUser.email(slug), passwordHash);
                    restored++;
                }
            }
        }
        return restored;
    }

    private boolean hasSeedUsers(String slug) {
        List<String> emails = SeedUsers.ALL.stream().map(seedUser -> seedUser.email(slug)).toList();
        String placeholders = String.join(", ", emails.stream().map(email -> "?").toList());
        Boolean found = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM app_user WHERE lower(email) IN (" + placeholders + "))",
                Boolean.class, emails.toArray());
        return Boolean.TRUE.equals(found);
    }

    private void restoreUser(long organisationId, SeedUsers.SeedUser seedUser, String email, String passwordHash) {
        String hash = seedUser.hasPassword() ? passwordHash : null;
        boolean active = seedUser.status() == UserStatus.ACTIVE;
        boolean firstLogin = !seedUser.hasPassword();
        List<Long> found = jdbc.queryForList(FIND_USER, Long.class, email);
        long userId;
        if (found.isEmpty()) {
            userId = jdbc.queryForObject(CREATE_USER, Long.class, organisationId, seedUser.firstName(),
                    seedUser.lastName(), email, seedUser.phone(), seedUser.role().name(), seedUser.status().name(),
                    hash, active, firstLogin);
        } else {
            userId = found.getFirst();
            jdbc.update(RESTORE_USER, organisationId, seedUser.firstName(), seedUser.lastName(), email,
                    seedUser.phone(), seedUser.role().name(), seedUser.status().name(), hash, active, firstLogin,
                    userId);
        }
        jdbc.update("DELETE FROM refresh_token WHERE id_user = ?", userId);
    }
}
