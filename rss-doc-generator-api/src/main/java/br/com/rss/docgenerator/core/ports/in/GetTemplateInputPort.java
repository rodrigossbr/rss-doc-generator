package br.com.rss.docgenerator.core.ports.in;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateFileDownload;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GetTemplateInputPort {

    DocumentTemplate findById(String id);

    DocumentTemplate findByCode(String code);

    Page<DocumentTemplate> findAll(TemplateType type, String search, Pageable pageable);

    TemplateFileDownload downloadById(String id);
}
