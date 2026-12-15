package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.entity.TemplateVariableDocument;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DocumentTemplateEntityMapper {

    public DocumentTemplateEntity toEntity(DocumentTemplate domain, String storageFileId) {
        return DocumentTemplateEntity.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .description(domain.getDescription())
                .type(domain.getType())
                .originalFileName(domain.getOriginalFileName())
                .contentType(domain.getContentType())
                .size(domain.getSize())
                .storageFileId(storageFileId)
                .variables(toVariableDocuments(domain.getVariables()))
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public DocumentTemplate toDomain(DocumentTemplateEntity entity) {
        return DocumentTemplate.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .type(entity.getType())
                .originalFileName(entity.getOriginalFileName())
                .contentType(entity.getContentType())
                .size(entity.getSize())
                .storageFileId(entity.getStorageFileId())
                .variables(toVariableDomains(entity.getVariables()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private List<TemplateVariableDocument> toVariableDocuments(List<TemplateVariable> variables) {
        if (variables == null || variables.isEmpty()) {
            return List.of();
        }
        return variables.stream()
                .map(var -> TemplateVariableDocument.builder()
                        .name(var.name())
                        .kind(var.kind())
                        .repeatable(var.repeatable())
                        .fields(toVariableDocuments(var.fields()))
                        .build())
                .toList();
    }

    private List<TemplateVariable> toVariableDomains(List<TemplateVariableDocument> docs) {
        if (docs == null || docs.isEmpty()) {
            return List.of();
        }
        return docs.stream()
                .map(doc -> new TemplateVariable(
                        doc.getName(),
                        doc.getKind(),
                        doc.isRepeatable(),
                        toVariableDomains(doc.getFields())))
                .toList();
    }
}
