package com.example.paypulse.api;

import com.example.paypulse.model.AuditAction;
import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;
import com.example.paypulse.service.AuditLogService;
import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.UserFixtures.TestUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AuditLogTransactionApiTest extends ApiIntegrationTest {

    private static final long UNSAVED_ENTITY_ID = -30L;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transaction;

    @BeforeEach
    void setUp() {
        transaction = new TransactionTemplate(transactionManager);
    }

    @Test
    void aRolledBackChangeLeavesNoAuditRow() {
        long userId = transaction.execute(status -> {
            long organisation = fixtures.organisation();
            TestUser admin = fixtures.user(organisation, UserRole.ADMIN, UserStatus.ACTIVE);
            TestUser user = fixtures.user(organisation, UserRole.USER, UserStatus.ACTIVE);
            jdbc.update("update app_user set role = 'ADMIN' where id_user = ?", user.id());
            auditLogService.record(admin.id(), AuditAction.USER_UPDATED, user.id(),
                    Map.of("role", "USER"), Map.of("role", "ADMIN"));
            assertThat(auditRowsFor(user.id())).isEqualTo(1);
            status.setRollbackOnly();
            return user.id();
        });

        assertThat(auditRowsFor(userId)).isZero();
    }

    @Test
    void auditRowsCannotBeWrittenOutsideTheTransactionOfTheChange() {
        assertThatThrownBy(() -> auditLogService.record(null, AuditAction.USER_UPDATED, UNSAVED_ENTITY_ID,
                Map.of("role", "USER"), Map.of("role", "ADMIN")))
                .isInstanceOf(IllegalTransactionStateException.class);

        assertThat(auditRowsFor(UNSAVED_ENTITY_ID)).isZero();
    }

    private long auditRowsFor(long entityId) {
        return jdbc.queryForObject("select count(*) from audit_log where entity_id = ?", Long.class, entityId);
    }
}
