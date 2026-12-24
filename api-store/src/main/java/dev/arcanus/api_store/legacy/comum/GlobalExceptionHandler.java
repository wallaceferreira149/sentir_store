package dev.arcanus.api_store.legacy.comum;

import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.domain.exceptions.ResourceNotFoundCustomException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String BASE = "urn:renatastore:erro:";

    @ExceptionHandler(ResourceNotFoundCustomException.class)
    public ProblemDetail naoEncontrado(ResourceNotFoundCustomException ex) {
        return problema(HttpStatus.NOT_FOUND, "nao-encontrado", "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail regraNegocio(RegraNegocioException ex) {
        ProblemDetail pd = problema(HttpStatus.CONFLICT, ex.getCodigo(), "Regra de negócio violada", ex.getMessage());
        pd.setProperty("codigo", ex.getCodigo());
        return pd;
    }

    @ExceptionHandler(ContaBloqueadaException.class)
    public ProblemDetail contaBloqueada(ContaBloqueadaException ex) {
        return problema(HttpStatus.LOCKED, "conta-bloqueada", "Conta bloqueada", ex.getMessage());
    }

    @ExceptionHandler(MuitasRequisicoesException.class)
    public ProblemDetail muitasRequisicoes(MuitasRequisicoesException ex) {
        return problema(HttpStatus.TOO_MANY_REQUESTS, "muitas-requisicoes", "Muitas requisições", ex.getMessage());
    }

    @ExceptionHandler(NaoAutenticadoException.class)
    public ProblemDetail naoAutenticadoSessao(NaoAutenticadoException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "sessao-invalida", "Sessão inválida", ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail credenciaisInvalidas(BadCredentialsException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "credenciais-invalidas", "Credenciais inválidas",
                "E-mail ou senha incorretos.");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail naoAutenticado(AuthenticationException ex) {
        return problema(HttpStatus.UNAUTHORIZED, "nao-autenticado", "Não autenticado", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail acessoNegado(AccessDeniedException ex) {
        return problema(HttpStatus.FORBIDDEN, "acesso-negado", "Acesso negado",
                "Você não tem permissão para executar esta ação.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacao(MethodArgumentNotValidException ex) {
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, "validacao", "Dados inválidos",
                "Um ou mais campos estão inválidos.");
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        pd.setProperty("errors", erros);
        return pd;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tipoInvalido(MethodArgumentTypeMismatchException ex) {
        return problema(HttpStatus.BAD_REQUEST, "parametro-invalido", "Parâmetro inválido",
                "Valor inválido para o parâmetro '%s'.".formatted(ex.getName()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridade(DataIntegrityViolationException ex) {
        return problema(HttpStatus.CONFLICT, "conflito-de-dados", "Conflito de dados",
                "A operação viola uma restrição de unicidade ou integridade.");
    }

    private ProblemDetail problema(HttpStatus status, String codigo, String titulo, String detalhe) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalhe);
        pd.setType(URI.create(BASE + codigo));
        pd.setTitle(titulo);
        pd.setProperty("codigo", codigo);
        return pd;
    }
}
