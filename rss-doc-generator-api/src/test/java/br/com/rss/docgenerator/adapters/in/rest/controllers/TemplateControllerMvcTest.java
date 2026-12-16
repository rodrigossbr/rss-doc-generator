package br.com.rss.docgenerator.adapters.in.rest.controllers;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rss.docgenerator.adapters.in.rest.handlers.GlobalExceptionHandler;
import br.com.rss.docgenerator.adapters.in.rest.mappers.TemplateRestMapper;
import br.com.rss.docgenerator.adapters.in.rest.request.UploadTemplateRequest;
import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide.SyntaxRule;
import br.com.rss.docgenerator.core.domain.TemplateExamplePayload;
import br.com.rss.docgenerator.core.domain.TemplateFileDownload;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.ports.in.DeleteTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplePayloadInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class TemplateControllerMvcTest {

    @Mock
    private UploadTemplateInputPort uploadTemplateUseCase;

    @Mock
    private UpdateTemplateInputPort updateTemplateUseCase;

    @Mock
    private GetTemplateInputPort getTemplateUseCase;

    @Mock
    private GetTemplateExamplePayloadInputPort getTemplateExamplePayloadUseCase;

    @Mock
    private GetTemplateExamplesInputPort getTemplateExamplesUseCase;

    @Mock
    private DeleteTemplateInputPort deleteTemplateUseCase;

    private TemplateRestMapper mapper;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mapper = new TemplateRestMapper();
        TemplateController controller = new TemplateController(
                uploadTemplateUseCase,
                updateTemplateUseCase,
                getTemplateUseCase,
                getTemplateExamplePayloadUseCase,
                getTemplateExamplesUseCase,
                deleteTemplateUseCase,
                mapper);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .addFilters(new RequestCorrelationFilter())
                .build();
    }

    @Test
    void shouldUploadAndUpdateTemplatesIncludingNestedVariablesAndMetadataOnly() throws Exception {
        DocumentTemplate saved = DocumentTemplate.builder()
                .id("tpl-100")
                .code("oficio-padrao")
                .name("Ofício Padrão")
                .type(TemplateType.JSON)
                .originalFileName("oficio.json")
                .contentType("application/json")
                .size(24)
                .variables(List.of(new TemplateVariable(
                        "itens", VariableKind.LIST, true,
                        List.of(TemplateVariable.simple("nome", VariableKind.TEXT)))))
                .build();

        when(uploadTemplateUseCase.execute(any())).thenReturn(saved);
        when(updateTemplateUseCase.execute(any())).thenReturn(saved.toBuilder().variables(null).build());

        MockMultipartFile file = new MockMultipartFile(
                "file", "oficio.json", "application/json", "{\"a\":1}".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/v1/templates")
                        .file(file)
                        .param("name", "Ofício Padrão")
                        .param("code", "oficio-padrao"))
                .andExpect(status().isCreated())
                .andExpect(header().exists(RequestCorrelationFilter.REQUEST_ID_HEADER))
                .andExpect(jsonPath("$.id").value("tpl-100"))
                .andExpect(jsonPath("$.variables[0].fields[0].name").value("nome"));

        // PUT com arquivo
        mockMvc.perform(multipart("/api/v1/templates/tpl-100")
                        .file(file)
                        .param("name", "Ofício v2")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variables").isEmpty());

        // PUT somente metadados (sem arquivo)
        mockMvc.perform(multipart("/api/v1/templates/tpl-100")
                        .param("name", "Ofício v3")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        }))
                .andExpect(status().isOk());
    }

    @Test
    void shouldListGetDownloadExamplesExamplePayloadsAndDeleteTemplates() throws Exception {
        DocumentTemplate tpl = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato")
                .type(TemplateType.DOCX)
                .originalFileName("contrato.docx")
                .contentType(TemplateType.DOCX.getMediaType())
                .size(10)
                .variables(List.of())
                .build();

        when(getTemplateUseCase.findAll(any(), any(), any())).thenReturn(new PageImpl<>(List.of(tpl)));
        when(getTemplateUseCase.findById("tpl-1")).thenReturn(tpl);
        when(getTemplateUseCase.findByCode("contrato")).thenReturn(tpl);
        when(getTemplateUseCase.downloadById("tpl-1")).thenReturn(new TemplateFileDownload(
                "contrato.docx", TemplateType.DOCX.getMediaType(), 4,
                new ByteArrayInputStream("docx".getBytes(StandardCharsets.UTF_8))));
        when(getTemplateUseCase.downloadById("tpl-unknown-size")).thenReturn(new TemplateFileDownload(
                "contrato.docx", TemplateType.DOCX.getMediaType(), -1,
                new ByteArrayInputStream("docx".getBytes(StandardCharsets.UTF_8))));

        TemplateExampleGuide guide = new TemplateExampleGuide(
                TemplateType.JSON, "FreeMarker", "exemplo.json", "application/json",
                "Resumo", List.of(new SyntaxRule("${x}", "Desc")), "{}", Map.of("x", 1));
        when(getTemplateExamplesUseCase.findAll()).thenReturn(List.of(guide));
        when(getTemplateExamplesUseCase.findByType(TemplateType.JSON)).thenReturn(guide);
        when(getTemplateExamplesUseCase.downloadByType(TemplateType.JSON)).thenReturn(
                new TemplateExampleFile(
                        TemplateType.JSON,
                        "exemplo.json",
                        "application/json",
                        "{}".getBytes(StandardCharsets.UTF_8)));

        TemplateExamplePayload payload = new TemplateExamplePayload(
                "tpl-1", "contrato", OutputFormat.PDFA, "contrato", false, Map.of("cliente", "Ana"));
        when(getTemplateExamplePayloadUseCase.findById(eq("tpl-1"), any())).thenReturn(payload);
        when(getTemplateExamplePayloadUseCase.findByCode(eq("contrato"), any())).thenReturn(payload);

        mockMvc.perform(get("/api/v1/templates").param("type", "DOCX").param("search", "cont"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("contrato"));

        mockMvc.perform(get("/api/v1/templates/tpl-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("tpl-1"));

        mockMvc.perform(get("/api/v1/templates/code/contrato"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("contrato"));

        mockMvc.perform(get("/api/v1/templates/tpl-1/download"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_LENGTH, "4"))
                .andExpect(content().bytes("docx".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(get("/api/v1/templates/tpl-unknown-size/download"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.CONTENT_LENGTH));

        mockMvc.perform(get("/api/v1/templates/examples"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].downloadUrl").value("/api/v1/templates/examples/JSON/download"));

        mockMvc.perform(get("/api/v1/templates/examples/JSON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("JSON"));

        mockMvc.perform(get("/api/v1/templates/examples/JSON/download"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("{}".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(get("/api/v1/templates/tpl-1/example-payload").param("outputFormat", "PDFA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outputFormat").value("PDFA"));

        mockMvc.perform(get("/api/v1/templates/code/contrato/example-payload").param("outputFormat", "PDFA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("contrato"));

        mockMvc.perform(delete("/api/v1/templates/tpl-1"))
                .andExpect(status().isNoContent());
        verify(deleteTemplateUseCase).execute("tpl-1");
    }

    @Test
    void shouldReturn409ConflictAnd400OnEmptyFileOrInvalidEnumAndThrowOnReadError() throws Exception {
        when(uploadTemplateUseCase.execute(any()))
                .thenThrow(new TemplateAlreadyExistsException("Código duplicado."));

        MockMultipartFile file = new MockMultipartFile(
                "file", "oficio.json", "application/json", "{\"a\":1}".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/v1/templates")
                        .file(file)
                        .param("name", "Ofício")
                        .param("code", "oficio-padrao"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Código duplicado."));

        MockMultipartFile emptyFile = new MockMultipartFile("file", "vazio.html", "text/html", new byte[0]);
        mockMvc.perform(multipart("/api/v1/templates/tpl-1")
                        .file(emptyFile)
                        .param("name", "Template Atualizado")
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O arquivo do template enviado não pode estar vazio."));

        mockMvc.perform(get("/api/v1/templates/examples/INVALID_FORMAT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Parâmetro Inválido"))
                .andExpect(jsonPath("$.detail", org.hamcrest.Matchers.containsString("ODT")));

        MultipartFile brokenFile = mock(MultipartFile.class);
        when(brokenFile.getBytes()).thenThrow(new IOException("read error"));
        UploadTemplateRequest req = new UploadTemplateRequest();
        req.setFile(brokenFile);
        req.setName("Broken");
        assertThatThrownBy(() -> mapper.toCommand(req))
                .isInstanceOf(InvalidTemplateFileException.class);
    }
}
