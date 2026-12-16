package br.com.rss.docgenerator.adapters.in.rest.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rss.docgenerator.adapters.in.rest.handlers.GlobalExceptionHandler;
import br.com.rss.docgenerator.adapters.in.rest.mappers.TemplateRestMapper;
import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.ports.in.DeleteTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplePayloadInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import br.com.rss.docgenerator.core.ports.in.GetTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UpdateTemplateInputPort;
import br.com.rss.docgenerator.core.ports.in.UploadTemplateInputPort;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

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

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TemplateController controller = new TemplateController(
                uploadTemplateUseCase,
                updateTemplateUseCase,
                getTemplateUseCase,
                getTemplateExamplePayloadUseCase,
                getTemplateExamplesUseCase,
                deleteTemplateUseCase,
                new TemplateRestMapper());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .addFilters(new RequestCorrelationFilter())
                .build();
    }

    @Test
    void shouldReturn201OnSuccessfulTemplateUpload() throws Exception {
        DocumentTemplate saved = DocumentTemplate.builder()
                .id("tpl-100")
                .code("oficio-padrao")
                .name("Ofício Padrão")
                .type(TemplateType.JSON)
                .originalFileName("oficio.json")
                .contentType("application/json")
                .size(24)
                .variables(List.of())
                .build();

        when(uploadTemplateUseCase.execute(any())).thenReturn(saved);

        MockMultipartFile file = new MockMultipartFile(
                "file", "oficio.json", "application/json", "{\"a\":1}".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/v1/templates")
                        .file(file)
                        .param("name", "Ofício Padrão")
                        .param("code", "oficio-padrao"))
                .andExpect(status().isCreated())
                .andExpect(header().exists(RequestCorrelationFilter.REQUEST_ID_HEADER))
                .andExpect(jsonPath("$.id").value("tpl-100"))
                .andExpect(jsonPath("$.code").value("oficio-padrao"))
                .andExpect(jsonPath("$.type").value("JSON"));
    }

    @Test
    void shouldReturn409ConflictWhenTemplateCodeAlreadyExists() throws Exception {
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
    }

    @Test
    void shouldReturn400WhenUpdatingTemplateWithEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "vazio.html", "text/html", new byte[0]);

        mockMvc.perform(multipart("/api/v1/templates/tpl-1")
                        .file(emptyFile)
                        .param("name", "Template Atualizado")
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O arquivo do template enviado não pode estar vazio."));
    }

    @Test
    void shouldReturn400WhenEnumPathVariableIsInvalid() throws Exception {
        mockMvc.perform(get("/api/v1/templates/examples/INVALID_FORMAT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Parâmetro Inválido"))
                .andExpect(jsonPath("$.detail", org.hamcrest.Matchers.containsString("ODT")));
    }
}
