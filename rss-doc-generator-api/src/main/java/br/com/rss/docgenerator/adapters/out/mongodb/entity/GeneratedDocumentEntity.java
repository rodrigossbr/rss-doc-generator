package br.com.rss.docgenerator.adapters.out.mongodb.entity;

import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "generated_documents")
public class GeneratedDocumentEntity {

    @Id
    private String id;

    @Indexed
    private String templateId;

    @Indexed
    private String code;

    private String templateName;
    private TemplateType templateType;
    private OutputFormat outputFormat;
    private String fileName;
    private String contentType;
    private long size;
    private String storageFileId;
    private Map<String, Object> inputData;

    @CreatedDate
    private Instant createdAt;
}
