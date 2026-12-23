package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.out.AuditLogPersistenceOutputPort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

@ExtendWith(MockitoExtension.class)
class AuditLogRecorderTest {

    @Mock
    private AuditLogPersistenceOutputPort persistencePort;

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void shouldRecordTemplateEventWithMdcRequestId() {
        AuditLogRecorder recorder = new AuditLogRecorder(persistencePort);
        MDC.put("requestId", "req-123");

        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato")
                .type(TemplateType.DOCX)
                .originalFileName("contrato.docx")
                .size(2048L)
                .build();

        recorder.recordTemplateEvent(AuditEventType.TEMPLATE_CREATED, template);

        ArgumentCaptor<AuditLogRecord> captor = ArgumentCaptor.forClass(AuditLogRecord.class);
        verify(persistencePort).save(captor.capture());
        AuditLogRecord saved = captor.getValue();
        assertThat(saved.getEventType()).isEqualTo(AuditEventType.TEMPLATE_CREATED);
        assertThat(saved.getStatus()).isEqualTo(AuditLogStatus.SUCCESS);
        assertThat(saved.getRequestId()).isEqualTo("req-123");
        assertThat(saved.getTemplateId()).isEqualTo("tpl-1");
        assertThat(saved.getTemplateCode()).isEqualTo("contrato");
        assertThat(saved.getSizeBytes()).isEqualTo(2048L);

        recorder.recordTemplateEvent(AuditEventType.TEMPLATE_DELETED, null);
    }

    @Test
    void shouldRecordDocumentGeneratedAndFailureWithTruncatedError() {
        AuditLogRecorder recorder = new AuditLogRecorder(persistencePort);
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-2")
                .code("certidao")
                .name("Certidão")
                .type(TemplateType.HTML)
                .build();

        recorder.recordDocumentGenerated(template, OutputFormat.PDFA, "certidao.pdf", 4096L, 85L, true, "doc-1");

        ArgumentCaptor<AuditLogRecord> captor = ArgumentCaptor.forClass(AuditLogRecord.class);
        verify(persistencePort).save(captor.capture());
        AuditLogRecord genLog = captor.getValue();
        assertThat(genLog.getEventType()).isEqualTo(AuditEventType.DOCUMENT_GENERATED);
        assertThat(genLog.getStoredCopy()).isTrue();
        assertThat(genLog.getGeneratedDocumentId()).isEqualTo("doc-1");
        assertThat(genLog.getDurationMs()).isEqualTo(85L);

        String hugeError = "Erro   com  espaços\n" + "x".repeat(600);
        recorder.recordDocumentGenerationFailed(template, OutputFormat.PDF, 12L, false, hugeError);
        recorder.recordDocumentGenerationFailed(null, OutputFormat.PDF, 5L, false, "   ");

        ArgumentCaptor<AuditLogRecord> errCaptor = ArgumentCaptor.forClass(AuditLogRecord.class);
        verify(persistencePort, org.mockito.Mockito.times(3)).save(errCaptor.capture());
        AuditLogRecord errLog = errCaptor.getAllValues().get(1);
        assertThat(errLog.getEventType()).isEqualTo(AuditEventType.DOCUMENT_GENERATION_FAILED);
        assertThat(errLog.getStatus()).isEqualTo(AuditLogStatus.ERROR);
        assertThat(errLog.getErrorMessage()).hasSize(500).endsWith("...");

        AuditLogRecord nullErrLog = errCaptor.getAllValues().get(2);
        assertThat(nullErrLog.getErrorMessage()).isEqualTo("Erro inesperado na geração do documento.");
    }

    @Test
    void shouldSwallowPersistenceErrorsInBestEffortMode() {
        AuditLogRecorder recorder = new AuditLogRecorder(persistencePort);
        when(persistencePort.save(any())).thenThrow(new RuntimeException("Mongo offline"));

        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .type(TemplateType.DOCX)
                .build();

        assertThatCode(() -> recorder.recordTemplateEvent(AuditEventType.TEMPLATE_CREATED, template))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldIgnoreNullTemplateWithoutCallingPersistence() {
        AuditLogRecorder recorder = new AuditLogRecorder(persistencePort);
        recorder.recordTemplateEvent(AuditEventType.TEMPLATE_UPDATED, null);
        verifyNoInteractions(persistencePort);
    }
}
