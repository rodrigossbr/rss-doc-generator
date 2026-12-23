package br.com.rss.docgenerator.adapters.in.rest.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rss.docgenerator.adapters.in.rest.handlers.GlobalExceptionHandler;
import br.com.rss.docgenerator.adapters.in.rest.mappers.AuditLogRestMapper;
import br.com.rss.docgenerator.core.domain.AuditLogFilter;
import br.com.rss.docgenerator.core.domain.AuditLogRecord;
import br.com.rss.docgenerator.core.domain.enums.AuditEventType;
import br.com.rss.docgenerator.core.domain.enums.AuditLogStatus;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.GetAuditLogsInputPort;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerMvcTest {

    @Mock
    private GetAuditLogsInputPort getAuditLogsUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuditLogController controller = new AuditLogController(getAuditLogsUseCase, new AuditLogRestMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void shouldReturnPagedAuditLogsWithFilters() throws Exception {
        AuditLogRecord logRecord = AuditLogRecord.builder()
                .id("log-1")
                .eventType(AuditEventType.DOCUMENT_GENERATED)
                .status(AuditLogStatus.SUCCESS)
                .requestId("req-abc")
                .templateId("tpl-1")
                .templateCode("contrato-padrao")
                .templateName("Contrato Padrão")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDF)
                .fileName("contrato-padrao.pdf")
                .sizeBytes(2048L)
                .durationMs(120L)
                .storedCopy(false)
                .createdAt(Instant.parse("2026-12-22T17:00:00Z"))
                .build();

        when(getAuditLogsUseCase.findAll(any(AuditLogFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(logRecord)));

        mockMvc.perform(get("/api/v1/audit-logs")
                        .param("eventType", "DOCUMENT_GENERATED")
                        .param("status", "SUCCESS")
                        .param("templateCode", "contrato-padrao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("log-1"))
                .andExpect(jsonPath("$.content[0].eventType").value("DOCUMENT_GENERATED"))
                .andExpect(jsonPath("$.content[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$.content[0].templateCode").value("contrato-padrao"))
                .andExpect(jsonPath("$.content[0].storedCopy").value(false))
                .andExpect(jsonPath("$.content[0].durationMs").value(120))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }
}
