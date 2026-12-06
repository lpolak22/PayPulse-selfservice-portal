package com.example.paypulse.repository;

import com.example.paypulse.model.AuditLog;
import org.hibernate.annotations.Immutable;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class AuditLogRepositoryTest {

    @Test
    void auditRowsCanOnlyBeAdded() {
        assertThat(Arrays.stream(AuditLogRepository.class.getMethods()).map(Method::getName))
                .containsExactly("save");
    }

    @Test
    void savedAuditRowsAreNeverUpdatedByHibernate() {
        assertThat(AuditLog.class.isAnnotationPresent(Immutable.class)).isTrue();
    }
}
