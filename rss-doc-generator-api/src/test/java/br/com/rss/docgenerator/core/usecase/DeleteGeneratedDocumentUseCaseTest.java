package br.com.rss.docgenerator.core.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.domain.GeneratedDocumentRecord;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.ports.out.GeneratedDocumentPersistenceOutputPort;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteGeneratedDocumentUseCaseTest {

    @Mock
    private GeneratedDocumentPersistenceOutputPort persistencePort;

    @Test
    void shouldDeleteExistingGeneratedDocumentAndThrowWhenMissing() {
        DeleteGeneratedDocumentUseCase useCase = new DeleteGeneratedDocumentUseCase(persistencePort);
        GeneratedDocumentRecord existing = GeneratedDocumentRecord.builder()
                .id("gen-1")
                .storageFileId("grid-1")
                .build();

        when(persistencePort.findById("gen-1")).thenReturn(Optional.of(existing));
        useCase.execute("gen-1");
        verify(persistencePort).deleteById("gen-1", "grid-1");

        when(persistencePort.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("missing"))
                .isInstanceOf(GeneratedDocumentNotFoundException.class);
    }
}
