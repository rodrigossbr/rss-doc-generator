package br.com.rss.docgenerator.adapters.out.mongodb.entity;

import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateVariableDocument {

    private String name;
    private VariableKind kind;
    private boolean repeatable;
    private List<TemplateVariableDocument> fields;
}
