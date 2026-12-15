package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.GeneratedDocument;
import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.ports.in.GetGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import java.io.InputStream;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetGeneratedDocumentUseCase implements GetGeneratedDocumentInputPort {

    private final GeneratedDocumentPersistenceOutputPort persistencePort;

    @Override
    public GeneratedDocumentRecord findById(String id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new GeneratedDocumentNotFoundException(
                        "Documento gerado não encontrado para o ID: " + id));
    }

    @Override
    public Page<GeneratedDocumentRecord> findAll(String templateId, String code, Pageable pageable) {
        if (templateId != null && !templateId.isBlank()) {
            return persistencePort.findByTemplateId(templateId.trim(), pageable);
        }
        if (code != null && !code.isBlank()) {
            return persistencePort.findByCode(code.trim().toLowerCase(Locale.ROOT), pageable);
        }
        return persistencePort.findAll(pageable);
    }

    @Override
    public GeneratedDocument downloadById(String id) {
        GeneratedDocumentRecord record = findById(id);
        InputStream stream = persistencePort.openFileStream(record.getStorageFileId());
        return new GeneratedDocument(
                record.getId(),
                record.getFileName(),
                record.getContentType(),
                record.getOutputFormat(),
                record.getSize(),
                stream);
    }
}
