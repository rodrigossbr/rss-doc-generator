package br.com.rss.docgenerator.adapters.out.mongodb;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.GeneratedDocumentEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.GeneratedDocumentEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.GeneratedDocumentRepository;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MongoGeneratedDocumentPersistenceAdapter implements GeneratedDocumentPersistenceOutputPort {

    private final GeneratedDocumentRepository repository;
    private final GeneratedDocumentEntityMapper mapper;
    private final GridFsTemplate gridFsTemplate;

    @Override
    public GeneratedDocumentRecord save(GeneratedDocumentRecord record, byte[] fileContent) {
        DBObject metadata = new BasicDBObject();
        metadata.put("kind", "generated_document");
        metadata.put("templateId", record.getTemplateId());
        metadata.put("code", record.getCode());
        metadata.put("outputFormat", record.getOutputFormat().name());

        ObjectId fileId = gridFsTemplate.store(
                new ByteArrayInputStream(fileContent),
                record.getFileName(),
                record.getContentType(),
                metadata
        );

        try {
            GeneratedDocumentEntity entity = mapper.toEntity(record, fileId.toHexString());
            GeneratedDocumentEntity saved = repository.save(entity);
            return mapper.toDomain(saved);
        } catch (RuntimeException ex) {
            deleteGridFsFile(fileId.toHexString());
            throw ex;
        }
    }

    @Override
    public Optional<GeneratedDocumentRecord> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<GeneratedDocumentRecord> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<GeneratedDocumentRecord> findByTemplateId(String templateId, Pageable pageable) {
        return repository.findByTemplateId(templateId, pageable).map(mapper::toDomain);
    }

    @Override
    public Page<GeneratedDocumentRecord> findByCode(String code, Pageable pageable) {
        return repository.findByCode(code, pageable).map(mapper::toDomain);
    }

    @Override
    public InputStream openFileStream(String storageFileId) {
        if (storageFileId == null || !ObjectId.isValid(storageFileId)) {
            throw new GeneratedDocumentNotFoundException(
                    "Arquivo do documento gerado não encontrado no storage (ID inválido: " + storageFileId + ").");
        }
        GridFSFile gridFsFile = gridFsTemplate.findOne(
                Query.query(Criteria.where("_id").is(new ObjectId(storageFileId)))
        );
        if (gridFsFile == null) {
            throw new GeneratedDocumentNotFoundException(
                    "Arquivo do documento gerado não encontrado no storage (ID: " + storageFileId + ").");
        }
        GridFsResource resource = gridFsTemplate.getResource(gridFsFile);
        try {
            return resource.getInputStream();
        } catch (IOException ex) {
            throw new DocumentGenerationException(
                    "Erro ao abrir stream do documento gerado no MongoDB GridFS.", ex);
        }
    }

    @Override
    public void deleteById(String id, String storageFileId) {
        repository.deleteById(id);
        deleteGridFsFile(storageFileId);
    }

    @Override
    public long deleteExpiredBefore(Instant cutoff, int batchSize) {
        int effectiveBatch = Math.max(1, batchSize);
        long totalDeleted = 0;
        List<GeneratedDocumentEntity> batch;

        do {
            batch = repository.findByCreatedAtBefore(cutoff, PageRequest.of(0, effectiveBatch));
            for (GeneratedDocumentEntity entity : batch) {
                deleteGridFsFile(entity.getStorageFileId());
                repository.deleteById(entity.getId());
                totalDeleted++;
            }
        } while (batch.size() == effectiveBatch);

        return totalDeleted;
    }

    private void deleteGridFsFile(String storageFileId) {
        if (storageFileId != null && ObjectId.isValid(storageFileId)) {
            gridFsTemplate.delete(Query.query(Criteria.where("_id").is(new ObjectId(storageFileId))));
        }
    }
}
