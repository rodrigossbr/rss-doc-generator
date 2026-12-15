package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.ports.in.DeleteGeneratedDocumentInputPort;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteGeneratedDocumentUseCase implements DeleteGeneratedDocumentInputPort {

    private final GeneratedDocumentPersistenceOutputPort persistencePort;

    @Override
    public void execute(String id) {
        GeneratedDocumentRecord record = persistencePort.findById(id)
                .orElseThrow(() -> new GeneratedDocumentNotFoundException(
                        "Documento gerado não encontrado para o ID: " + id));

        persistencePort.deleteById(record.getId(), record.getStorageFileId());
    }
}
