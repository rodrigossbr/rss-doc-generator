package br.com.rss.docgenerator.adapters.out.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.GeneratedDocumentEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.AuditInputDataSanitizer;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.GeneratedDocumentEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.GeneratedDocumentRepository;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.domain.enums.OutputFormat;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import com.mongodb.DBObject;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@ExtendWith(MockitoExtension.class)
class MongoGeneratedDocumentPersistenceAdapterTest {

    @Mock
    private GeneratedDocumentRepository repository;

    @Mock
    private GridFsTemplate gridFsTemplate;

    private MongoGeneratedDocumentPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new MongoGeneratedDocumentPersistenceAdapter(
                repository,
                new GeneratedDocumentEntityMapper(new AuditInputDataSanitizer()),
                gridFsTemplate);
    }

    @Test
    void shouldSaveAndRollbackGridFsOnRepositoryError() {
        ObjectId storedId = new ObjectId();
        GeneratedDocumentRecord record = GeneratedDocumentRecord.builder()
                .templateId("tpl-1")
                .code("portaria")
                .templateName("Portaria")
                .templateType(TemplateType.DOCX)
                .outputFormat(OutputFormat.PDFA)
                .fileName("portaria.pdf")
                .contentType("application/pdf")
                .size(8)
                .inputData(Map.of("numero", "001"))
                .build();
        byte[] content = "%PDF-1.7".getBytes(StandardCharsets.UTF_8);

        when(gridFsTemplate.store(any(InputStream.class), eq("portaria.pdf"), eq("application/pdf"), any(DBObject.class)))
                .thenReturn(storedId);
        when(repository.save(any(GeneratedDocumentEntity.class)))
                .thenAnswer(inv -> {
                    GeneratedDocumentEntity e = inv.getArgument(0);
                    e.setId("gen-1");
                    return e;
                });

        GeneratedDocumentRecord saved = adapter.save(record, content);
        assertThat(saved.getId()).isEqualTo("gen-1");
        assertThat(saved.getStorageFileId()).isEqualTo(storedId.toHexString());

        when(repository.save(any(GeneratedDocumentEntity.class)))
                .thenThrow(new IllegalStateException("mongo error"));
        assertThatThrownBy(() -> adapter.save(record, content))
                .isInstanceOf(IllegalStateException.class);
        verify(gridFsTemplate).delete(any(Query.class));
    }

    @Test
    void shouldQueryHistoryOpenStreamAndHandleErrors() throws Exception {
        GeneratedDocumentEntity entity = GeneratedDocumentEntity.builder()
                .id("gen-1")
                .templateId("tpl-1")
                .code("portaria")
                .outputFormat(OutputFormat.PDF)
                .build();
        Pageable pageable = PageRequest.of(0, 10);

        when(repository.findById("gen-1")).thenReturn(Optional.of(entity));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(repository.findByTemplateId("tpl-1", pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(repository.findByCode("portaria", pageable)).thenReturn(new PageImpl<>(List.of(entity)));

        assertThat(adapter.findById("gen-1")).isPresent();
        assertThat(adapter.findAll(pageable).getContent()).hasSize(1);
        assertThat(adapter.findByTemplateId("tpl-1", pageable).getContent()).hasSize(1);
        assertThat(adapter.findByCode("portaria", pageable).getContent()).hasSize(1);

        String validId = new ObjectId().toHexString();
        GridFSFile gridFsFile = mock(GridFSFile.class);
        GridFsResource resource = mock(GridFsResource.class);

        when(gridFsTemplate.findOne(any(Query.class))).thenReturn(gridFsFile);
        when(gridFsTemplate.getResource(gridFsFile)).thenReturn(resource);
        when(resource.getInputStream()).thenReturn(new ByteArrayInputStream("pdf".getBytes(StandardCharsets.UTF_8)));

        try (InputStream in = adapter.openFileStream(validId)) {
            assertThat(in.readAllBytes()).isEqualTo("pdf".getBytes(StandardCharsets.UTF_8));
        }

        when(resource.getInputStream()).thenThrow(new IOException("broken"));
        assertThatThrownBy(() -> adapter.openFileStream(validId))
                .isInstanceOf(DocumentGenerationException.class);

        assertThatThrownBy(() -> adapter.openFileStream(null))
                .isInstanceOf(GeneratedDocumentNotFoundException.class);
        assertThatThrownBy(() -> adapter.openFileStream("invalid-oid"))
                .isInstanceOf(GeneratedDocumentNotFoundException.class);

        when(gridFsTemplate.findOne(any(Query.class))).thenReturn(null);
        assertThatThrownBy(() -> adapter.openFileStream(validId))
                .isInstanceOf(GeneratedDocumentNotFoundException.class);
    }

    @Test
    void shouldDeleteByIdAndDeleteExpiredInMultipleBatches() {
        String validId1 = new ObjectId().toHexString();
        String validId2 = new ObjectId().toHexString();

        adapter.deleteById("gen-1", validId1);
        adapter.deleteById("gen-2", null);
        adapter.deleteById("gen-3", "invalid");

        Instant cutoff = Instant.parse("2026-11-01T00:00:00Z");
        GeneratedDocumentEntity e1 = GeneratedDocumentEntity.builder().id("old-1").storageFileId(validId1).build();
        GeneratedDocumentEntity e2 = GeneratedDocumentEntity.builder().id("old-2").storageFileId(validId2).build();
        GeneratedDocumentEntity e3 = GeneratedDocumentEntity.builder().id("old-3").storageFileId(null).build();

        when(repository.findByCreatedAtBefore(eq(cutoff), any(Pageable.class)))
                .thenReturn(List.of(e1, e2))
                .thenReturn(List.of(e3));

        long removed = adapter.deleteExpiredBefore(cutoff, 2);

        assertThat(removed).isEqualTo(3L);
        verify(repository).deleteById("old-1");
        verify(repository).deleteById("old-2");
        verify(repository).deleteById("old-3");
        verify(gridFsTemplate, times(3)).delete(any(Query.class));
    }
}
