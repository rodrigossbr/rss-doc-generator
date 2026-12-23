package br.com.rss.docgenerator.adapters.in.rest.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rss.docgenerator.adapters.in.rest.handlers.GlobalExceptionHandler;
import br.com.rss.docgenerator.adapters.in.rest.mappers.GeneratedDocumentRestMapper;
import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.RetentionPolicy;
import br.com.rss.docgenerator.core.domain.SupportedDocumentType;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.ExternalServiceException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.DeleteGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GenerateDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GetGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.in.GetRetentionPolicyInputPort;
import br.com.rss.docgenerator.core.ports.in.GetSupportedDocumentTypesInputPort;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class DocumentControllerMvcTest {

    @Mock
    private GenerateDocumentInputPort generateDocumentUseCase;

    @Mock
    private GetGeneratedDocumentInputPort getGeneratedDocumentUseCase;

    @Mock
    private DeleteGeneratedDocumentInputPort deleteGeneratedDocumentUseCase;

    @Mock
    private GetSupportedDocumentTypesInputPort getSupportedDocumentTypesUseCase;

    @Mock
    private GetRetentionPolicyInputPort getRetentionPolicyUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DocumentController controller = new DocumentController(
                generateDocumentUseCase,
                getGeneratedDocumentUseCase,
                deleteGeneratedDocumentUseCase,
                getSupportedDocumentTypesUseCase,
                getRetentionPolicyUseCase,
                new GeneratedDocumentRestMapper());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .addFilters(new RequestCorrelationFilter())
                .build();
    }

    @Test
    void shouldStreamGeneratedPdfWithAndWithoutStoredIdAndUnknownSize() throws Exception {
        byte[] pdfBytes = "%PDF-1.7-SAMPLE".getBytes(StandardCharsets.UTF_8);
        GeneratedDocument stored = GeneratedDocument.fromBytes(
                "gen-doc-42", "portaria.pdf", "application/pdf", OutputFormat.PDFA, pdfBytes);

        when(generateDocumentUseCase.execute(any())).thenReturn(stored);

        mockMvc.perform(post("/api/v1/documents/generate")
                        .header(RequestCorrelationFilter.REQUEST_ID_HEADER, "req-gov-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "portaria",
                                  "outputFormat": "PDFA",
                                  "pdfUa": true,
                                  "storeCopy": true,
                                  "data": { "numero": "001/2026" }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(RequestCorrelationFilter.REQUEST_ID_HEADER, "req-gov-001"))
                .andExpect(header().string(DocumentController.GENERATED_DOCUMENT_ID_HEADER, "gen-doc-42"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("portaria.pdf")))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdfBytes));

        GeneratedDocument transientDoc = new GeneratedDocument(
                null, "temp.txt", "text/plain; charset=UTF-8", OutputFormat.TXT, -1,
                new ByteArrayInputStream("ok".getBytes(StandardCharsets.UTF_8)));
        when(generateDocumentUseCase.execute(any())).thenReturn(transientDoc);

        mockMvc.perform(post("/api/v1/documents/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"aviso\", \"data\": {}}"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(DocumentController.GENERATED_DOCUMENT_ID_HEADER))
                .andExpect(header().doesNotExist(HttpHeaders.CONTENT_LENGTH));
    }

    @Test
    void shouldListFindByIdDownloadAndDeleteStoredDocuments() throws Exception {
        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .id("gen-1")
                .templateId("tpl-1")
                .code("portaria")
                .templateName("Portaria")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDFA)
                .fileName("portaria.pdf")
                .contentType("application/pdf")
                .size(8)
                .inputData(Map.of("numero", "001"))
                .createdAt(Instant.parse("2026-12-16T10:00:00Z"))
                .build();

        when(getGeneratedDocumentUseCase.findAll(any(), any(), any())).thenReturn(new PageImpl<>(List.of(record)));
        when(getGeneratedDocumentUseCase.findById("gen-1")).thenReturn(record);
        when(getGeneratedDocumentUseCase.downloadById("gen-1")).thenReturn(
                GeneratedDocument.fromBytes("gen-1", "portaria.pdf", "application/pdf",
                        OutputFormat.PDFA, "%PDF-1.7".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(get("/api/v1/documents").param("code", "portaria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("gen-1"))
                .andExpect(jsonPath("$.content[0].outputFormat").value("PDFA"));

        mockMvc.perform(get("/api/v1/documents/gen-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("portaria.pdf"));

        mockMvc.perform(get("/api/v1/documents/gen-1/download"))
                .andExpect(status().isOk())
                .andExpect(header().string(DocumentController.GENERATED_DOCUMENT_ID_HEADER, "gen-1"))
                .andExpect(content().bytes("%PDF-1.7".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(delete("/api/v1/documents/gen-1"))
                .andExpect(status().isNoContent());
        verify(deleteGeneratedDocumentUseCase).execute("gen-1");
    }

    @Test
    void shouldReturn400WithProblemDetailAndRequestIdOnValidationAndMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/documents/generate")
                        .header(RequestCorrelationFilter.REQUEST_ID_HEADER, "req-val-400")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outputFormat\": \"PDF\", \"data\": {}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de Validação"))
                .andExpect(jsonPath("$.requestId").value("req-val-400"));

        mockMvc.perform(post("/api/v1/documents/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição Malformada"));
    }

    @Test
    void shouldReturn422OnTemplateRenderingErrorAnd502OnGotenbergFailure() throws Exception {
        doThrow(new DocumentGenerationException("Falha ao renderizar o template."))
                .when(generateDocumentUseCase).execute(any());

        mockMvc.perform(post("/api/v1/documents/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"dados\", \"data\": {}}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Erro na Geração do Documento"));

        doThrow(new ExternalServiceException("Falha ao comunicar com o Gotenberg."))
                .when(generateDocumentUseCase).execute(any());

        mockMvc.perform(post("/api/v1/documents/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"portaria\", \"outputFormat\": \"PDFA\", \"data\": {}}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("Falha em Serviço Externo"));
    }

    @Test
    void shouldReturn404WhenTemplateNotFoundAnd500SafelyOnUnexpectedError() throws Exception {
        doThrow(new TemplateNotFoundException("Template não encontrado."))
                .when(generateDocumentUseCase).execute(any());

        mockMvc.perform(post("/api/v1/documents/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"inexistente\", \"data\": {}}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Template não encontrado."));

        doThrow(new RuntimeException("sensitive internal stack message"))
                .when(generateDocumentUseCase).execute(any());

        mockMvc.perform(post("/api/v1/documents/generate")
                        .header(RequestCorrelationFilter.REQUEST_ID_HEADER, "req-err-500")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\": \"portaria\", \"data\": {}}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro Interno do Servidor"))
                .andExpect(jsonPath("$.requestId").value("req-err-500"))
                .andExpect(jsonPath("$.detail",
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("sensitive"))));
    }

    @Test
    void shouldListSupportedDocumentTypes() throws Exception {
        when(getSupportedDocumentTypesUseCase.execute()).thenReturn(List.of(
                new SupportedDocumentType(
                        TemplateType.ODT,
                        "odt",
                        TemplateType.ODT.getMediaType(),
                        OutputFormat.ODT,
                        List.of(OutputFormat.ODT, OutputFormat.PDF, OutputFormat.PDFA))
        ));

        mockMvc.perform(get("/api/v1/documents/supported-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("ODT"))
                .andExpect(jsonPath("$[0].supportedOutputFormats[2]").value("PDFA"));
    }

    @Test
    void shouldReturnActiveRetentionPolicy() throws Exception {
        when(getRetentionPolicyUseCase.execute())
                .thenReturn(new RetentionPolicy(30, 90, "0 0 3 * * *", 500));

        mockMvc.perform(get("/api/v1/documents/retention-policy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generatedDocumentsDays").value(30))
                .andExpect(jsonPath("$.generatedDocumentsAutoCleanupEnabled").value(true))
                .andExpect(jsonPath("$.auditLogsDays").value(90))
                .andExpect(jsonPath("$.auditLogsAutoCleanupEnabled").value(true))
                .andExpect(jsonPath("$.cleanupCron").value("0 0 3 * * *"))
                .andExpect(jsonPath("$.batchSize").value(500));
    }
}
