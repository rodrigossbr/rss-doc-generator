package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.entity.TemplateVariableDocument;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class DocumentTemplateEntityMapperTest {

    private final DocumentTemplateEntityMapper mapper = new DocumentTemplateEntityMapper();

    @Test
    void shouldMapBetweenDomainAndEntityIncludingNestedAndNullVariables() {
        Instant now = Instant.parse("2026-12-16T10:00:00Z");
        TemplateVariable nested = new TemplateVariable(
                "itens",
                VariableKind.LIST,
                true,
                List.of(TemplateVariable.simple("nome", VariableKind.TEXT)));

        DocumentTemplate domain = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato")
                .description("Desc")
                .type(TemplateType.DOCX)
                .originalFileName("contrato.docx")
                .contentType(TemplateType.DOCX.getMediaType())
                .size(512)
                .variables(List.of(nested))
                .createdAt(now)
                .updatedAt(now)
                .build();

        DocumentTemplateEntity entity = mapper.toEntity(domain, "file-1");
        assertThat(entity.getStorageFileId()).isEqualTo("file-1");
        assertThat(entity.getVariables()).hasSize(1);
        assertThat(entity.getVariables().getFirst().getFields()).hasSize(1);

        DocumentTemplate back = mapper.toDomain(entity);
        assertThat(back.getCode()).isEqualTo("contrato");
        assertThat(back.getVariables()).hasSize(1);
        assertThat(back.getVariables().getFirst().fields()).hasSize(1);

        // Variáveis nulas e vazias
        DocumentTemplate withNullVars = domain.toBuilder().variables(null).build();
        assertThat(mapper.toEntity(withNullVars, "file-2").getVariables()).isEmpty();

        DocumentTemplateEntity entityNullVars = DocumentTemplateEntity.builder()
                .id("tpl-2")
                .variables(null)
                .build();
        assertThat(mapper.toDomain(entityNullVars).getVariables()).isEmpty();

        DocumentTemplateEntity entityEmptyVars = DocumentTemplateEntity.builder()
                .id("tpl-3")
                .variables(List.of())
                .build();
        assertThat(mapper.toDomain(entityEmptyVars).getVariables()).isEmpty();

        TemplateVariableDocument varNullFields = TemplateVariableDocument.builder()
                .name("campo")
                .kind(VariableKind.TEXT)
                .fields(null)
                .build();
        DocumentTemplateEntity entityWithVarNullFields = DocumentTemplateEntity.builder()
                .id("tpl-4")
                .variables(List.of(varNullFields))
                .build();
        assertThat(mapper.toDomain(entityWithVarNullFields).getVariables().getFirst().fields()).isEmpty();
    }
}
