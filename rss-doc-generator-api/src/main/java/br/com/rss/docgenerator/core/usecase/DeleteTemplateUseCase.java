package br.com.rss.docgenerator.core.usecase;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.in.DeleteTemplateInputPort;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteTemplateUseCase implements DeleteTemplateInputPort {

    private final TemplatePersistenceOutputPort persistencePort;

    @Override
    public void execute(String id) {
        DocumentTemplate template = persistencePort.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template não encontrado para o ID: " + id));

        persistencePort.deleteById(template.getId(), template.getStorageFileId());
    }
}
