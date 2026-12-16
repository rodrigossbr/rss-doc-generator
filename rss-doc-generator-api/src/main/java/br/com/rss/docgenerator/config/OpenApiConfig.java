package br.com.rss.docgenerator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RSS Document Generator API")
                        .version("1.0.0")
                        .description("Microsserviço para upload de templates (DOCX, ODT, XLSX, ODS, HTML, XML, "
                                + "JSON, CSV e TXT) e geração de documentos em formato nativo, PDF, PDF/A-2b (PDFA) "
                                + "e PDF/UA (ISO 14289) via Gotenberg, com charset e quebra de linha configuráveis.")
                        .contact(new Contact()
                                .name("Rodrigo S. Santos")
                                .email("rodrigoss.br@gmail.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://github.com/rodrigossbr/rss-doc-generator/blob/main/LICENSE")));
    }
}
