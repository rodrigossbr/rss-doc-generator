package br.com.rss.docgenerator.adapters.out.mongodb;

import br.com.rss.docgenerator.adapters.out.mongodb.entity.DocumentTemplateEntity;
import br.com.rss.docgenerator.adapters.out.mongodb.mapper.DocumentTemplateEntityMapper;
import br.com.rss.docgenerator.adapters.out.mongodb.repository.DocumentTemplateRepository;
import br.com.rss.docgenerator.config.CacheConfig;
import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MongoTemplatePersistenceAdapter implements TemplatePersistenceOutputPort {

    private final DocumentTemplateRepository repository;
    private final DocumentTemplateEntityMapper mapper;
    private final MongoTemplate mongoTemplate;
    private final GridFsTemplate gridFsTemplate;

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_ID, key = "#result.id", condition = "#result != null"),
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_CODE, key = "#result.code", condition = "#result != null")
    })
    public DocumentTemplate save(DocumentTemplate template, byte[] fileContent) {
        ObjectId fileId = gridFsTemplate.store(
                new ByteArrayInputStream(fileContent),
                template.getOriginalFileName(),
                template.getContentType()
        );
        try {
            DocumentTemplateEntity entity = mapper.toEntity(template, fileId.toHexString());
            DocumentTemplateEntity saved = repository.save(entity);
            return mapper.toDomain(saved);
        } catch (DuplicateKeyException ex) {
            deleteGridFsFile(fileId.toHexString());
            throw new TemplateAlreadyExistsException(
                    "Já existe um template cadastrado com o código '" + template.getCode() + "'.");
        } catch (RuntimeException ex) {
            deleteGridFsFile(fileId.toHexString());
            throw ex;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_ID, key = "#template.id"),
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_CODE, allEntries = true)
    })
    public DocumentTemplate update(DocumentTemplate template, byte[] newFileContent) {
        String previousStorageFileId = template.getStorageFileId();
        String activeStorageFileId = previousStorageFileId;
        String newlyUploadedFileId = null;

        if (newFileContent != null && newFileContent.length > 0) {
            ObjectId newFileId = gridFsTemplate.store(
                    new ByteArrayInputStream(newFileContent),
                    template.getOriginalFileName(),
                    template.getContentType()
            );
            newlyUploadedFileId = newFileId.toHexString();
            activeStorageFileId = newlyUploadedFileId;
        }

        try {
            DocumentTemplateEntity entity = mapper.toEntity(template, activeStorageFileId);
            DocumentTemplateEntity saved = repository.save(entity);
            if (newlyUploadedFileId != null) {
                deleteGridFsFile(previousStorageFileId);
            }
            return mapper.toDomain(saved);
        } catch (DuplicateKeyException ex) {
            if (newlyUploadedFileId != null) {
                deleteGridFsFile(newlyUploadedFileId);
            }
            throw new TemplateAlreadyExistsException(
                    "Já existe um template cadastrado com o código '" + template.getCode() + "'.");
        } catch (RuntimeException ex) {
            if (newlyUploadedFileId != null) {
                deleteGridFsFile(newlyUploadedFileId);
            }
            throw ex;
        }
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.TEMPLATES_BY_ID, key = "#id", unless = "#result == null || #result.isEmpty()")
    public Optional<DocumentTemplate> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.TEMPLATES_BY_CODE, key = "#code",
            unless = "#result == null || #result.isEmpty()")
    public Optional<DocumentTemplate> findByCode(String code) {
        return repository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return repository.existsByCode(code);
    }

    @Override
    public Page<DocumentTemplate> findAll(TemplateType type, String search, Pageable pageable) {
        Query query = new Query();
        if (type != null) {
            query.addCriteria(Criteria.where("type").is(type));
        }
        if (search != null && !search.isBlank()) {
            String escapedPattern = Pattern.quote(search.trim());
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("name").regex(escapedPattern, "i"),
                    Criteria.where("code").regex(escapedPattern, "i")
            ));
        }

        Query pagedQuery = Query.of(query).with(pageable);
        List<DocumentTemplate> content = mongoTemplate.find(pagedQuery, DocumentTemplateEntity.class).stream()
                .map(mapper::toDomain)
                .toList();

        return PageableExecutionUtils.getPage(
                content,
                pageable,
                () -> mongoTemplate.count(query, DocumentTemplateEntity.class)
        );
    }

    @Override
    public byte[] loadFileContent(String storageFileId) {
        GridFsResource resource = resolveGridFsResource(storageFileId);
        try {
            return resource.getContentAsByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao ler o arquivo do template no MongoDB GridFS.", ex);
        }
    }

    @Override
    public InputStream openFileStream(String storageFileId) {
        GridFsResource resource = resolveGridFsResource(storageFileId);
        try {
            return resource.getInputStream();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao abrir stream do template no MongoDB GridFS.", ex);
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_ID, key = "#id"),
            @CacheEvict(cacheNames = CacheConfig.TEMPLATES_BY_CODE, allEntries = true)
    })
    public void deleteById(String id, String storageFileId) {
        repository.deleteById(id);
        deleteGridFsFile(storageFileId);
    }

    private GridFsResource resolveGridFsResource(String storageFileId) {
        if (storageFileId == null || !ObjectId.isValid(storageFileId)) {
            throw new TemplateNotFoundException(
                    "Arquivo binário do template não encontrado no storage (ID inválido: " + storageFileId + ").");
        }
        GridFSFile gridFsFile = gridFsTemplate.findOne(
                Query.query(Criteria.where("_id").is(new ObjectId(storageFileId)))
        );
        if (gridFsFile == null) {
            throw new TemplateNotFoundException(
                    "Arquivo binário do template não encontrado no storage (ID: " + storageFileId + ").");
        }
        return gridFsTemplate.getResource(gridFsFile);
    }

    private void deleteGridFsFile(String storageFileId) {
        if (storageFileId != null && ObjectId.isValid(storageFileId)) {
            gridFsTemplate.delete(Query.query(Criteria.where("_id").is(new ObjectId(storageFileId))));
        }
    }
}
