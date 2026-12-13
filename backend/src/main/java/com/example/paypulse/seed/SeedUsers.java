package com.example.paypulse.seed;

import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;

import java.util.List;
import java.util.Locale;

public final class SeedUsers {

    public static final List<SeedUser> ALL = List.of(
            new SeedUser("admin1", "Admin", "One", "+385911111111", UserRole.ADMIN, UserStatus.ACTIVE, true),
            new SeedUser("admin2", "Admin", "Two", "+385911111112", UserRole.ADMIN, UserStatus.ACTIVE, true),
            new SeedUser("user1", "User", "One", "+385922222221", UserRole.USER, UserStatus.ACTIVE, true),
            new SeedUser("user2", "User", "Two", "+385922222222", UserRole.USER, UserStatus.ACTIVE, true),
            new SeedUser("user3", "User", "Three", "+385922222223", UserRole.USER, UserStatus.ACTIVE, true),
            new SeedUser("deactivated", "Deactivated", "User", "+385933333333",
                    UserRole.USER, UserStatus.INACTIVE, true),
            new SeedUser("pending", "Pending", "User", "+385944444444",
                    UserRole.USER, UserStatus.PENDING_ACTIVATION, false)
    );

    private SeedUsers() {
    }

    public static String organisationSlug(String organisationName) {
        return organisationName
                .toLowerCase(Locale.ROOT)
                .replace("j.d.o.o.", "")
                .replace("d.o.o.", "")
                .trim()
                .replaceAll("[^a-z0-9]+", "-");
    }

    public record SeedUser(String emailPrefix, String firstName, String lastName, String phone,
                           UserRole role, UserStatus status, boolean hasPassword) {

        public String email(String organisationSlug) {
            return emailPrefix + "." + organisationSlug + "@paypulse.test";
        }
    }
}
