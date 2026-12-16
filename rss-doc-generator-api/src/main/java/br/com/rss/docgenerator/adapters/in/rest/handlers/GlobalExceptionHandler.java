package br.com.rss.docgenerator.adapters.in.rest.handlers;

import br.com.rss.docgenerator.config.web.RequestCorrelationFilter;
import br.com.rss.docgenerator.core.exception.BusinessException;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.ExternalServiceException;
import br.com.rss.docgenerator.core.exception.GeneratedDocumentNotFoundException;
import br.com.rss.docgenerator.core.exception.IncompatibleOutputFormatException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import br.com.rss.docgenerator.core.exception.TemplateAlreadyExistsException;
import br.com.rss.docgenerator.core.exception.TemplateNotFoundException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex) {

        HttpStatus status = switch (ex) {
            case TemplateNotFoundException _ -> HttpStatus.NOT_FOUND;
            case GeneratedDocumentNotFoundException _ -> HttpStatus.NOT_FOUND;
            case TemplateAlreadyExistsException _ -> HttpStatus.CONFLICT;
            case IncompatibleOutputFormatException _ -> HttpStatus.UNPROCESSABLE_CONTENT;
            case DocumentGenerationException _ -> HttpStatus.UNPROCESSABLE_CONTENT;
            case ExternalServiceException _ -> HttpStatus.BAD_GATEWAY;
            case InvalidTemplateFileException _ -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.BAD_REQUEST;
        };

        if (status.is5xxServerError()) {
            log.error("Erro de serviço externo [{}]: {}", status.value(), ex.getMessage(), ex);
        } else {
            log.warn("Erro de negócio [{}]: {}", status.value(), ex.getMessage());
        }

        String title = switch (ex) {
            case ExternalServiceException _ -> "Falha em Serviço Externo";
            case DocumentGenerationException _ -> "Erro na Geração do Documento";
            default -> "Erro de Negócio";
        };

        return buildProblemDetail(status, title, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();

        String detail = errors.isEmpty() ? "Requisição inválida." : errors.getFirst();
        ProblemDetail problemDetail = buildProblemDetail(HttpStatus.BAD_REQUEST, "Erro de Validação", detail);
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex) {
        return buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Requisição Malformada",
                "Corpo da requisição JSON inválido ou com valor incompatível para algum campo/enum."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = "Valor inválido '" + ex.getValue() + "' para o parâmetro '" + ex.getName() + "'.";
        Class<?> requiredType = ex.getRequiredType();
        if (requiredType != null && requiredType.isEnum()) {
            String allowedValues = Arrays.stream(requiredType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            detail += " Valores aceitos: " + allowedValues + ".";
        }

        return buildProblemDetail(HttpStatus.BAD_REQUEST, "Parâmetro Inválido", detail);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return buildProblemDetail(
                HttpStatus.CONTENT_TOO_LARGE,
                "Arquivo Muito Grande",
                "O arquivo enviado excede o tamanho máximo permitido."
        );
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Erro interno inesperado ao processar requisição", ex);
        return buildProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro Interno do Servidor",
                "Ocorreu um erro interno inesperado. Consulte o suporte informando o identificador da requisição."
        );
    }

    private ProblemDetail buildProblemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setProperty("timestamp", Instant.now());
        String requestId = MDC.get(RequestCorrelationFilter.MDC_REQUEST_ID_KEY);
        if (requestId != null) {
            problemDetail.setProperty("requestId", requestId);
        }
        return problemDetail;
    }
}
