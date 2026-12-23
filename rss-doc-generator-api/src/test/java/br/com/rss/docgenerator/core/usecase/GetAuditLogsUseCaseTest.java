package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class GetAuditLogsUseCaseTest {

    @Mock
    private AuditLogPersistenceOutputPort persistencePort;

    @Test
    void shouldNormalizeFilterAndDelegateToPersistencePort() {
        GetAuditLogsUseCase useCase = new GetAuditLogsUseCase(persistencePort);
        Pageable pageable = PageRequest.of(0, 20);
        Page<AuditLogRecord> expected = new PageImpl<>(List.of(
                AuditLogRecord.builder()
                        .id("log-1")
                        .eventType(AuditEventType.DOCUMENT_GENERATED)
                        .status(AuditLogStatus.SUCCESS)
                        .build()
        ));
        when(persistencePort.findAll(any(AuditLogFilter.class), eq(pageable))).thenReturn(expected);

        AuditLogFilter rawFilter = new AuditLogFilter(
                AuditEventType.DOCUMENT_GENERATED,
                AuditLogStatus.SUCCESS,
                "  Contrato-Padrao  ",
                "  tpl-1  ",
                "   "
        );
        Page<AuditLogRecord> result = useCase.findAll(rawFilter, pageable);

        assertThat(result.getContent()).hasSize(1);
        ArgumentCaptor<AuditLogFilter> captor = ArgumentCaptor.forClass(AuditLogFilter.class);
        verify(persistencePort).findAll(captor.capture(), eq(pageable));
        AuditLogFilter normalized = captor.getValue();
        assertThat(normalized.templateCode()).isEqualTo("contrato-padrao");
        assertThat(normalized.templateId()).isEqualTo("tpl-1");
        assertThat(normalized.requestId()).isNull();

        useCase.findAll(null, pageable);
    }
}
