package br.com.rss.docgenerator.core.domain;

import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import java.util.List;

public record TemplateVariable(
        String name,
        VariableKind kind,
        boolean repeatable,
        List<TemplateVariable> fields
) {

    public TemplateVariable {
        fields = fields == null ? List.of() : List.copyOf(fields);
    }

    public static TemplateVariable simple(String name, VariableKind kind) {
        return new TemplateVariable(name, kind, kind == VariableKind.LIST, List.of());
    }
}
