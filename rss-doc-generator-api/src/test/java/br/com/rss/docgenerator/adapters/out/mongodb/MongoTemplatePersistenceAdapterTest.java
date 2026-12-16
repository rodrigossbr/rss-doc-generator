package br.com.rss.docgenerator.adapters.out.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.DocumentTemplateEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.DocumentTemplateRepository;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@ExtendWith(MockitoExtension.class)
class MongoTemplatePersistenceAdapterTest {

    @Mock
    private DocumentTemplateRepository repository;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private GridFsTemplate gridFsTemplate;

    private MongoTemplatePersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new MongoTemplatePersistenceAdapter(
                repository,
                new DocumentTemplateEntityMapper(),
                mongoTemplate,
                gridFsTemplate);
    }

    @Test
    void shouldSaveTemplateAndCleanUpGridFsOnDuplicateOrRuntimeError() {
        ObjectId storedId = new ObjectId();
        DocumentTemplate template = DocumentTemplate.builder()
                .code("contrato")
                .name("Contrato")
                .type(TemplateType.HTML)
                .originalFileName("contrato.html")
                .contentType("text/html")
                .size(10)
                .build();
        byte[] bytes = "<h1>Hi</h1>".getBytes(StandardCharsets.UTF_8);

        when(gridFsTemplate.store(any(InputStream.class), eq("contrato.html"), eq("text/html")))
                .thenReturn(storedId);
        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenAnswer(inv -> {
                    DocumentTemplateEntity entity = inv.getArgument(0);
                    entity.setId("tpl-1");
                    return entity;
                });

        DocumentTemplate saved = adapter.save(template, bytes);
        assertThat(saved.getId()).isEqualTo("tpl-1");
        assertThat(saved.getStorageFileId()).isEqualTo(storedId.toHexString());

        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenThrow(new DuplicateKeyException("dup"));
        assertThatThrownBy(() -> adapter.save(template, bytes))
                .isInstanceOf(TemplateAlreadyExistsException.class);
        verify(gridFsTemplate).delete(any(Query.class));

        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenThrow(new IllegalStateException("db down"));
        assertThatThrownBy(() -> adapter.save(template, bytes))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldUpdateMetadataOnlyAndWithNewFileHandlingErrors() {
        ObjectId oldFileId = new ObjectId();
        ObjectId newFileId = new ObjectId();
        DocumentTemplate template = DocumentTemplate.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato v2")
                .type(TemplateType.HTML)
                .originalFileName("v2.html")
                .contentType("text/html")
                .storageFileId(oldFileId.toHexString())
                .build();

        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Sem novo arquivo (null e vazio)
        DocumentTemplate metaOnly = adapter.update(template, null);
        assertThat(metaOnly.getStorageFileId()).isEqualTo(oldFileId.toHexString());
        assertThat(adapter.update(template, new byte[0]).getStorageFileId())
                .isEqualTo(oldFileId.toHexString());
        verify(gridFsTemplate, never()).delete(any(Query.class));

        // Com novo arquivo -> salva novo e remove antigo
        when(gridFsTemplate.store(any(InputStream.class), eq("v2.html"), eq("text/html")))
                .thenReturn(newFileId);
        byte[] newBytes = "<p>v2</p>".getBytes(StandardCharsets.UTF_8);
        DocumentTemplate replaced = adapter.update(template, newBytes);
        assertThat(replaced.getStorageFileId()).isEqualTo(newFileId.toHexString());
        verify(gridFsTemplate).delete(any(Query.class));

        // DuplicateKey com novo arquivo e sem novo arquivo
        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenThrow(new DuplicateKeyException("dup"));
        assertThatThrownBy(() -> adapter.update(template, newBytes))
                .isInstanceOf(TemplateAlreadyExistsException.class);
        assertThatThrownBy(() -> adapter.update(template, null))
                .isInstanceOf(TemplateAlreadyExistsException.class);

        // RuntimeException com novo arquivo e sem novo arquivo
        when(repository.save(any(DocumentTemplateEntity.class)))
                .thenThrow(new IllegalStateException("fail"));
        assertThatThrownBy(() -> adapter.update(template, newBytes))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> adapter.update(template, null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldFindByIdCodeExistsAndFindAllWithFilters() {
        DocumentTemplateEntity entity = DocumentTemplateEntity.builder()
                .id("tpl-1")
                .code("contrato")
                .name("Contrato")
                .type(TemplateType.DOCX)
                .build();

        when(repository.findById("tpl-1")).thenReturn(Optional.of(entity));
        when(repository.findByCode("contrato")).thenReturn(Optional.of(entity));
        when(repository.existsByCode("contrato")).thenReturn(true);

        assertThat(adapter.findById("tpl-1")).isPresent();
        assertThat(adapter.findByCode("contrato")).isPresent();
        assertThat(adapter.existsByCode("contrato")).isTrue();

        when(mongoTemplate.find(any(Query.class), eq(DocumentTemplateEntity.class)))
                .thenReturn(List.of(entity));
        when(mongoTemplate.count(any(Query.class), eq(DocumentTemplateEntity.class)))
                .thenReturn(1L);

        Page<DocumentTemplate> filtered = adapter.findAll(
                TemplateType.DOCX, "contrato", PageRequest.of(0, 1));
        assertThat(filtered.getContent()).hasSize(1);
        assertThat(filtered.getTotalElements()).isEqualTo(1L);

        Page<DocumentTemplate> unfiltered = adapter.findAll(null, "   ", PageRequest.of(0, 10));
        assertThat(unfiltered.getContent()).hasSize(1);

        Page<DocumentTemplate> nullSearch = adapter.findAll(null, null, PageRequest.of(0, 10));
        assertThat(nullSearch.getContent()).hasSize(1);
    }

    @Test
    void shouldLoadContentOpenStreamAndHandleGridFsErrorsAndDelete() throws Exception {
        String validId = new ObjectId().toHexString();
        GridFSFile gridFsFile = mock(GridFSFile.class);
        GridFsResource resource = mock(GridFsResource.class);

        when(gridFsTemplate.findOne(any(Query.class))).thenReturn(gridFsFile);
        when(gridFsTemplate.getResource(gridFsFile)).thenReturn(resource);
        when(resource.getContentAsByteArray()).thenReturn("abc".getBytes(StandardCharsets.UTF_8));
        when(resource.getInputStream()).thenReturn(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)));

        assertThat(adapter.loadFileContent(validId)).isEqualTo("abc".getBytes(StandardCharsets.UTF_8));
        try (InputStream in = adapter.openFileStream(validId)) {
            assertThat(in.readAllBytes()).isEqualTo("abc".getBytes(StandardCharsets.UTF_8));
        }

        // IOExceptions ao ler conteúdo e abrir stream
        when(resource.getContentAsByteArray()).thenThrow(new IOException("io"));
        assertThatThrownBy(() -> adapter.loadFileContent(validId))
                .isInstanceOf(DocumentGenerationException.class);

        when(resource.getInputStream()).thenThrow(new IOException("io"));
        assertThatThrownBy(() -> adapter.openFileStream(validId))
                .isInstanceOf(DocumentGenerationException.class);

        // Storage ID inválido, nulo ou ausente no GridFS
        assertThatThrownBy(() -> adapter.loadFileContent(null))
                .isInstanceOf(TemplateNotFoundException.class);
        assertThatThrownBy(() -> adapter.loadFileContent("not-an-objectid"))
                .isInstanceOf(TemplateNotFoundException.class);

        when(gridFsTemplate.findOne(any(Query.class))).thenReturn(null);
        assertThatThrownBy(() -> adapter.openFileStream(validId))
                .isInstanceOf(TemplateNotFoundException.class);

        // Delete com ID válido, nulo e inválido
        adapter.deleteById("tpl-1", validId);
        adapter.deleteById("tpl-2", null);
        adapter.deleteById("tpl-3", "invalid-id");
        verify(repository).deleteById("tpl-1");
        verify(repository).deleteById("tpl-2");
        verify(repository).deleteById("tpl-3");
        verify(gridFsTemplate).delete(any(Query.class));
    }
}
