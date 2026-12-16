package br.com.rss.docgenerator.core.ports.out;

import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import java.io.InputStream;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GeneratedDocumentPersistenceOutputPort {

    GeneratedDocumentRecord save(GeneratedDocumentRecord record, byte[] fileContent);

    Optional<GeneratedDocumentRecord> findById(String id);

    Page<GeneratedDocumentRecord> findAll(Pageable pageable);

    Page<GeneratedDocumentRecord> findByTemplateId(String templateId, Pageable pageable);

    Page<GeneratedDocumentRecord> findByCode(String code, Pageable pageable);

    InputStream openFileStream(String storageFileId);

    void deleteById(String id, String storageFileId);

    long deleteExpiredBefore(Instant cutoff, int batchSize);
}
