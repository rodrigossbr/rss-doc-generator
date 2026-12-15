package br.com.rss.docgenerator.adapters.out.mongodb.mapper;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.GeneratedDocumentEntity;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeneratedDocumentEntityMapper {

    private final AuditInputDataSanitizer inputDataSanitizer;

    public GeneratedDocumentEntity toEntity(GeneratedDocumentRecord domain, String storageFileId) {
        return GeneratedDocumentEntity.builder()
                .id(domain.getId())
                .templateId(domain.getTemplateId())
                .code(domain.getCode())
                .templateName(domain.getTemplateName())
                .templateType(domain.getTemplateType())
                .outputFormat(domain.getOutputFormat())
                .fileName(domain.getFileName())
                .contentType(domain.getContentType())
                .size(domain.getSize())
                .storageFileId(storageFileId)
                .inputData(inputDataSanitizer.sanitize(domain.getInputData()))
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public GeneratedDocumentRecord toDomain(GeneratedDocumentEntity entity) {
        return GeneratedDocumentRecord.builder()
                .id(entity.getId())
                .templateId(entity.getTemplateId())
                .code(entity.getCode())
                .templateName(entity.getTemplateName())
                .templateType(entity.getTemplateType())
                .outputFormat(entity.getOutputFormat())
                .fileName(entity.getFileName())
                .contentType(entity.getContentType())
                .size(entity.getSize())
                .storageFileId(entity.getStorageFileId())
                .inputData(entity.getInputData())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
