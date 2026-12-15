package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.domain.TemplateFileDownload;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.GetTemplateInputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import java.io.InputStream;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTemplateUseCase implements GetTemplateInputPort {

    private final TemplatePersistenceOutputPort persistencePort;

    @Override
    public DocumentTemplate findById(String id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o ID: " + id));
    }

    @Override
    public DocumentTemplate findByCode(String code) {
        String normalizedCode = code == null ? "" : code.trim().toLowerCase(Locale.ROOT);
        return persistencePort.findByCode(normalizedCode)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o código: " + code));
    }

    @Override
    public Page<DocumentTemplate> findAll(TemplateType type, String search, Pageable pageable) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        return persistencePort.findAll(type, normalizedSearch, pageable);
    }

    @Override
    public TemplateFileDownload downloadById(String id) {
        DocumentTemplate template = findById(id);
        InputStream stream = persistencePort.openFileStream(template.getStorageFileId());
        return new TemplateFileDownload(
                template.getOriginalFileName(),
                template.getContentType(),
                template.getSize(),
                stream
        );
    }
}
