package br.com.rss.docgenerator.adapters.in.rest.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.rss.docgenerator.adapters.in.rest.handlers.GlobalExceptionHandler;
import br.com.rss.docgenerator.adapters.in.rest.mappers.TemplateRestMapper;
import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import br.com.rss.docgenerator.core.domain.TemplateExampleFile;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide;
import br.com.rss.docgenerator.core.domain.TemplateExampleGuide.SyntaxRule;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.ports.in.GetTemplateExamplesInputPort;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class TemplateExampleControllerMvcTest {

    @Mock
    private GetTemplateExamplesInputPort getTemplateExamplesUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TemplateExampleController controller = new TemplateExampleController(
                getTemplateExamplesUseCase,
                new TemplateRestMapper());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new RequestCorrelationFilter())
                .build();
    }

    @Test
    void shouldListGetByTypeAndDownloadTemplateExamples() throws Exception {
        TemplateExampleGuide guide = new TemplateExampleGuide(
                TemplateType.JSON,
                "FreeMarker",
                "exemplo.json",
                "application/json",
                "Resumo",
                List.of(new SyntaxRule("${x}", "Desc")),
                "{}",
                Map.of("x", 1));

        when(getTemplateExamplesUseCase.findAll()).thenReturn(List.of(guide));
        when(getTemplateExamplesUseCase.findByType(TemplateType.JSON)).thenReturn(guide);
        when(getTemplateExamplesUseCase.downloadByType(TemplateType.JSON)).thenReturn(
                new TemplateExampleFile(
                        TemplateType.JSON,
                        "exemplo.json",
                        "application/json",
                        "{}".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(get("/api/v1/template-examples"))
                .andExpect(status().isOk())
                .andExpect(header().exists(RequestCorrelationFilter.REQUEST_ID_HEADER))
                .andExpect(jsonPath("$[0].type").value("JSON"))
                .andExpect(jsonPath("$[0].downloadUrl").value("/api/v1/template-examples/JSON/download"));

        mockMvc.perform(get("/api/v1/template-examples/JSON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("JSON"))
                .andExpect(jsonPath("$.downloadUrl").value("/api/v1/template-examples/JSON/download"));

        mockMvc.perform(get("/api/v1/template-examples/JSON/download"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_LENGTH, "2"))
                .andExpect(content().bytes("{}".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void shouldDownloadOdtAsOctetStreamToPreventSwaggerTextCorruption() throws Exception {
        byte[] binaryZipSample = new byte[] {0x50, 0x4B, 0x03, 0x04, (byte) 0xFF, (byte) 0xFE, (byte) 0x80};
        when(getTemplateExamplesUseCase.downloadByType(TemplateType.ODT)).thenReturn(
                new TemplateExampleFile(
                        TemplateType.ODT,
                        "exemplo-template.odt",
                        TemplateType.ODT.getMediaType(),
                        binaryZipSample));

        mockMvc.perform(get("/api/v1/template-examples/ODT/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("exemplo-template.odt")))
                .andExpect(content().bytes(binaryZipSample));
    }

    @Test
    void shouldReturn400WhenTemplateTypeIsInvalid() throws Exception {
        mockMvc.perform(get("/api/v1/template-examples/INVALID_FORMAT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Parâmetro Inválido"))
                .andExpect(jsonPath("$.detail", containsString("ODT")));
    }
}
