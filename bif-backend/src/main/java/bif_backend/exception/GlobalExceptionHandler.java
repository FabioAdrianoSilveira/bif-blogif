package bif_backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail handleNotFound(RecursoNaoEncontradoException ex, HttpServletRequest request) {
        logger.warn("Recurso não encontrado em {}: {}", request.getRequestURI(), ex.getMessage());
        return criarProblemDetail(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(ConflitoDeDadosException.class)
    public ProblemDetail handleConflict(ConflitoDeDadosException ex, HttpServletRequest request) {
        logger.warn("Conflito de dados em {}: {}", request.getRequestURI(), ex.getMessage());
        return criarProblemDetail(HttpStatus.CONFLICT, "Conflito de dados", ex.getMessage(), request);
    }

    @ExceptionHandler(NaoAutenticadoException.class)
    public ProblemDetail handleUnauthorized(NaoAutenticadoException ex, HttpServletRequest request) {
        logger.warn("Falha de autenticação em {}: {}", request.getRequestURI(), ex.getMessage());
        return criarProblemDetail(HttpStatus.UNAUTHORIZED, "Não autenticado", ex.getMessage(), request);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ProblemDetail handleForbidden(AcessoNegadoException ex, HttpServletRequest request) {
        logger.warn("Acesso negado em {}: {}", request.getRequestURI(), ex.getMessage());
        return criarProblemDetail(HttpStatus.FORBIDDEN, "Acesso negado", ex.getMessage(), request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ProblemDetail handleUnprocessable(RegraDeNegocioException ex, HttpServletRequest request) {
        logger.warn("Violação de regra de negócio em {}: {}", request.getRequestURI(), ex.getMessage());
        return criarProblemDetail(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", ex.getMessage(),
                request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> erros = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Valor inválido",
                        (a, b) -> a));
        logger.warn("Erro de validação em {}: {}", request.getRequestURI(), erros);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Um ou mais campos da requisição são inválidos.",
                request);
        problem.setProperty("campos", erros);
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        logger.error("Erro interno inesperado em {}: ", request.getRequestURI(), ex);
        return criarProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro inesperado ao processar a solicitação.",
                request);
    }

    private ProblemDetail criarProblemDetail(HttpStatus status, String title, String detail,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("https://httpstatuses.com/" + status.value()));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}