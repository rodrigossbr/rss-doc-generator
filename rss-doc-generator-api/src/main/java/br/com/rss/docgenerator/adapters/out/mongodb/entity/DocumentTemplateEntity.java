package br.com.rss.docgenerator.adapters.out.mongodb.entity;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "document_templates")
@CompoundIndex(name = "idx_type_createdAt", def = "{'type': 1, 'createdAt': -1}")
public class DocumentTemplateEntity {

    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String name;
    private String description;
    private TemplateType type;
    private String originalFileName;
    private String contentType;
    private long size;
    private String storageFileId;
    private List<TemplateVariableDocument> variables;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
