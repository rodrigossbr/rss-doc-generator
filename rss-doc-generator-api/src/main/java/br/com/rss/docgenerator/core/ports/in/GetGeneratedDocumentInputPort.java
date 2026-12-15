package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GetGeneratedDocumentInputPort {

    GeneratedDocumentRecord findById(String id);

    Page<GeneratedDocumentRecord> findAll(String templateId, String code, Pageable pageable);

    GeneratedDocument downloadById(String id);
}
