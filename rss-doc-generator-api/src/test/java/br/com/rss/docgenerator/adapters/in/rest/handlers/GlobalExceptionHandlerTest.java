package br.com.rss.docgenerator.adapters.in.rest.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.rss.docgenerator.core.exception.BusinessException;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleAllBusinessExceptionBranchesWithoutMdc() {
        MDC.clear();

        assertThat(handler.handleBusinessException(new GeneratedDocumentNotFoundException("missing")).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(handler.handleBusinessException(new IncompatibleOutputFormatException("bad")).getStatus())
                .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT.value());
        assertThat(handler.handleBusinessException(new InvalidTemplateFileException("invalid")).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST.value());
        ProblemDetail generic = handler.handleBusinessException(new BusinessException("generic"));
        assertThat(generic.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(generic.getProperties()).doesNotContainKey("requestId");
    }

    @Test
    void shouldHandleEmptyValidationErrorsNonEnumMismatchAndMaxUploadSize() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getAllErrors()).thenReturn(List.of());
        MethodArgumentNotValidException emptyVal = mock(MethodArgumentNotValidException.class);
        when(emptyVal.getBindingResult()).thenReturn(bindingResult);

        ProblemDetail valProblem = handler.handleValidation(emptyVal);
        assertThat(valProblem.getDetail()).isEqualTo("Requisição inválida.");

        MethodArgumentTypeMismatchException nonEnum = mock(MethodArgumentTypeMismatchException.class);
        when(nonEnum.getValue()).thenReturn("abc");
        when(nonEnum.getName()).thenReturn("page");
        when(nonEnum.getRequiredType()).thenReturn((Class) Integer.class);
        assertThat(handler.handleTypeMismatch(nonEnum).getDetail()).doesNotContain("Valores aceitos");

        MethodArgumentTypeMismatchException nullType = mock(MethodArgumentTypeMismatchException.class);
        when(nullType.getValue()).thenReturn("abc");
        when(nullType.getName()).thenReturn("x");
        when(nullType.getRequiredType()).thenReturn(null);
        assertThat(handler.handleTypeMismatch(nullType).getDetail()).contains("Valor inválido");

        ProblemDetail maxUpload = handler.handleMaxUploadSize(new MaxUploadSizeExceededException(1024));
        assertThat(maxUpload.getStatus()).isEqualTo(HttpStatus.CONTENT_TOO_LARGE.value());
    }
}
