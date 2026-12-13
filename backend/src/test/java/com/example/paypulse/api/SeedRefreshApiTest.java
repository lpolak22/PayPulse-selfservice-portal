package com.example.paypulse.api;

import com.example.paypulse.model.Organisation;
import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;
import com.example.paypulse.repository.AppUserRepository;
import com.example.paypulse.repository.OrganisationRepository;
import com.example.paypulse.seed.SeedUsers;
import com.example.paypulse.seed.config.SeedProperties;
import com.example.paypulse.seed.service.UserSeedService;
import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.TransactionFixtures;
import com.example.paypulse.support.UserFixtures.TestUser;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties = "seed.maintenance.token=test-maintenance-token")
class SeedRefreshApiTest extends ApiIntegrationTest {

    private static final String PATH = "/api/maintenance/seed/refresh";
    private static final String HEADER = "X-Maintenance-Token";
    private static final String TOKEN = "test-maintenance-token";
    private static final String OLD_TIME = "2020-01-10T08:00:00+01:00";

    @Value("${seed.maintenance.test-password}")
    private String seedPassword;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private EntityManager entityManager;

    private long organisationId;
    private String slug;

    @BeforeEach
    void seed() {
        organisationId = fixtures.organisation();
        Organisation organisation = organisationRepository.findById(organisationId).orElseThrow();
        slug = SeedUsers.organisationSlug(organisation.getName());
        new UserSeedService(appUserRepository, new BCryptPasswordEncoder(4), new SeedProperties(seedPassword, 0, 0))
                .createUsersForOrganisation(organisation);
        appUserRepository.flush();
        entityManager.clear();

        TransactionFixtures transactions = new TransactionFixtures(jdbc);
        long terminalId = transactions.terminal(organisationId);
        long acquirerId = transactions.acquirer();
        jdbc.update("delete from transaction where source_id like 'SEED-TXN-%'");
        jdbc.update("""
                insert into transaction (id_terminal, id_acquirer, source_id, amount, currency, status, raw_data)
                values (?, ?, 'SEED-TXN-1', 10.00, 'EUR', 'APPROVED', jsonb_build_object(
                    'transaction_at', cast(? as text), 'type', 'SALE', 'card_brand', 'VISA',
                    'sales_channel', 'POS', 'masked_pan', '411111******1111'))
                """, terminalId, acquirerId, OLD_TIME);
    }

    @Test
    void correctTokenMovesSeedTransactionsAndRestoresSeedUsers() throws Exception {
        refresh()
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.movedTransactions").value(1))
                .andExpect(jsonPath("$.restoredUsers").value(SeedUsers.ALL.size()));

        assertThat(seedTransactionTime()).isNotEqualTo(OLD_TIME);
    }

    @Test
    void changedSeedAdminIsPutBack() throws Exception {
        jdbc.update("""
                update app_user set first_name = 'Changed', role = 'USER', status = 'INACTIVE', is_active = false,
                    password_hash = null, failed_login_count = 5, locked_until = now() + interval '15 minutes'
                where lower(email) = ?
                """, email("admin1"));

        refresh().andExpect(status().isOk());

        Map<String, Object> admin = userByEmail(email("admin1"));
        assertThat(admin).containsEntry("first_name", "Admin").containsEntry("role", "ADMIN")
                .containsEntry("status", "ACTIVE").containsEntry("is_active", true)
                .containsEntry("locked_until", null);
        assertThat(((Number) admin.get("failed_login_count")).intValue()).isZero();
        postLogin(email("admin1"), seedPassword).andExpect(status().isOk());
    }

    @Test
    void deletedSeedUserComesBack() throws Exception {
        jdbc.update("update app_user set deleted_at = now(), is_active = false where lower(email) = ?", email("user3"));

        refresh().andExpect(status().isOk());

        assertThat(userByEmail(email("user3"))).containsEntry("deleted_at", null);
        postLogin(email("user3"), seedPassword).andExpect(status().isOk());
    }

    @Test
    void seedUserWithAChangedEmailIsCreatedAgainAndTheRenamedAccountStays() throws Exception {
        jdbc.update("update app_user set email = 'renamed@paypulse-test.example' where lower(email) = ?", email("user2"));

        refresh().andExpect(status().isOk());

        postLogin(email("user2"), seedPassword).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from app_user where email = 'renamed@paypulse-test.example'",
                Integer.class)).isOne();
    }

    @Test
    void deactivatedAndPendingSeedUsersKeepTheirSeedState() throws Exception {
        jdbc.update("update app_user set status = 'ACTIVE', is_active = true where lower(email) in (?, ?)",
                email("deactivated"), email("pending"));

        refresh().andExpect(status().isOk());

        assertThat(userByEmail(email("deactivated"))).containsEntry("status", "INACTIVE");
        assertThat(userByEmail(email("pending"))).containsEntry("status", "PENDING_ACTIVATION")
                .containsEntry("password_hash", null).containsEntry("is_first_login", true);
    }

    @Test
    void usersCreatedInTheAppStayAsTheyAre() throws Exception {
        TestUser created = fixtures.user(organisationId, UserRole.USER, UserStatus.INACTIVE);
        Map<String, Object> before = fixtures.row(created.id());

        refresh().andExpect(status().isOk());

        assertThat(fixtures.row(created.id())).isEqualTo(before);
    }

    @Test
    void organisationWithoutSeedUsersGetsNone() throws Exception {
        long otherOrganisation = fixtures.organisation();
        String otherName = jdbc.queryForObject("select name from organisation where id_organisation = ?",
                String.class, otherOrganisation);

        refresh().andExpect(status().isOk());

        assertThat(jdbc.queryForObject("select count(*) from app_user where lower(email) like ?", Integer.class,
                "%." + SeedUsers.organisationSlug(otherName) + "@paypulse.test")).isZero();
    }

    @Test
    void seedUsersAreSignedOutAndOtherUsersStaySignedIn() throws Exception {
        login(new TestUser(userId(email("admin1")), email("admin1")), seedPassword);
        TestUser created = fixtures.user(organisationId, UserRole.ADMIN, UserStatus.ACTIVE);
        login(created);

        refresh().andExpect(status().isOk());

        assertThat(refreshTokens(userId(email("admin1")))).isZero();
        assertThat(refreshTokens(created.id())).isOne();
    }

    @Test
    void wrongTokenIsRejectedAndNothingChanges() throws Exception {
        jdbc.update("update app_user set status = 'INACTIVE', is_active = false where lower(email) = ?",
                email("admin1"));

        mockMvc.perform(post(PATH).header(HEADER, "wrong-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        assertThat(seedTransactionTime()).isEqualTo(OLD_TIME);
        assertThat(userByEmail(email("admin1"))).containsEntry("status", "INACTIVE");
    }

    @Test
    void missingTokenIsRejected() throws Exception {
        mockMvc.perform(post(PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        assertThat(seedTransactionTime()).isEqualTo(OLD_TIME);
    }

    @Test
    void signedInAdminWithoutTokenIsRejected() throws Exception {
        performAs(fixtures.user(organisationId, UserRole.ADMIN, UserStatus.ACTIVE), post(PATH))
                .andExpect(status().isUnauthorized());

        assertThat(seedTransactionTime()).isEqualTo(OLD_TIME);
    }

    @Test
    void onlyPostIsOpen() throws Exception {
        mockMvc.perform(get(PATH).header(HEADER, TOKEN))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions refresh() throws Exception {
        ResultActions result = mockMvc.perform(post(PATH).header(HEADER, TOKEN));
        entityManager.clear();
        return result;
    }

    private void login(TestUser user, String password) throws Exception {
        postLogin(user.email(), password).andExpect(status().isOk());
    }

    private String email(String prefix) {
        return SeedUsers.ALL.stream().filter(user -> user.emailPrefix().equals(prefix)).findFirst()
                .orElseThrow().email(slug);
    }

    private Map<String, Object> userByEmail(String email) {
        return jdbc.queryForMap("select * from app_user where lower(email) = ? and deleted_at is null", email);
    }

    private long userId(String email) {
        return ((Number) userByEmail(email).get("id_user")).longValue();
    }

    private int refreshTokens(long userId) {
        return jdbc.queryForObject("select count(*) from refresh_token where id_user = ?", Integer.class, userId);
    }

    private String seedTransactionTime() {
        return jdbc.queryForObject("select raw_data ->> 'transaction_at' from transaction where source_id = 'SEED-TXN-1'",
                String.class);
    }
}
