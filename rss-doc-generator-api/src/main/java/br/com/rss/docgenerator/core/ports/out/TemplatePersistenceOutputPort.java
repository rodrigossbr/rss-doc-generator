package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import java.io.InputStream;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TemplatePersistenceOutputPort {

    DocumentTemplate save(DocumentTemplate template, byte[] fileContent);

    DocumentTemplate update(DocumentTemplate template, byte[] newFileContent);

    Optional<DocumentTemplate> findById(String id);

    Optional<DocumentTemplate> findByCode(String code);

    boolean existsByCode(String code);

    Page<DocumentTemplate> findAll(TemplateType type, String search, Pageable pageable);

    byte[] loadFileContent(String storageFileId);

    InputStream openFileStream(String storageFileId);

    void deleteById(String id, String storageFileId);
}
