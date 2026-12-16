package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.DocumentTemplate;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import br.com.rss.docgenerator.core.ports.out.TemplatePersistenceOutputPort;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteTemplateUseCaseTest {

    @Mock
    private TemplatePersistenceOutputPort persistencePort;

    @Test
    void shouldDeleteExistingTemplateAndThrowWhenMissing() {
        DeleteTemplateUseCase useCase = new DeleteTemplateUseCase(persistencePort);
        DocumentTemplate existing = DocumentTemplate.builder()
                .id("tpl-1")
                .storageFileId("file-1")
                .build();

        when(persistencePort.findById("tpl-1")).thenReturn(Optional.of(existing));
        useCase.execute("tpl-1");
        verify(persistencePort).deleteById("tpl-1", "file-1");

        when(persistencePort.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("missing"))
                .isInstanceOf(TemplateNotFoundException.class);
    }
}
