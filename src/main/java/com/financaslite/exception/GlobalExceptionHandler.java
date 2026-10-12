package com.financaslite.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tratamento centralizado de erros: toda falha vira um JSON padronizado (ErroResponse). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 400 - campos inválidos ou ausentes (Bean Validation). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos", "Corrija os campos indicados.", campos);
    }

    /** 400 - JSON malformado, data em formato errado, enum inexistente etc. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> formatoInvalido(HttpMessageNotReadableException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Formato inválido",
                "Corpo da requisição ilegível: verifique o JSON, datas (aaaa-mm-dd) e valores de tipo.", null);
    }

    /** 400 - parâmetro da URL com tipo errado (ex.: ano=abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoParametro(MethodArgumentTypeMismatchException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O parâmetro '" + ex.getName() + "' tem um valor inválido.", null);
    }

    /** 400 - parâmetro obrigatório da URL ausente (ex.: usuarioId). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> parametroAusente(MissingServletRequestParameterException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro ausente",
                "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", null);
    }

    /** 400 - regra de negócio violada. */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraNegocio(RegraNegocioException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Regra de negócio", ex.getMessage(), null);
    }

    /** 404 - registro não existe. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage(), null);
    }

    /** 409 - duplicidade (email, categoria, orçamento do mês). */
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> conflito(ConflitoException ex) {
        return resposta(HttpStatus.CONFLICT, "Conflito", ex.getMessage(), null);
    }

    /** 409 - rede de segurança para UNIQUE/FK violadas direto no banco. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade: {}", ex.getMostSpecificCause().getMessage());
        return resposta(HttpStatus.CONFLICT, "Violação de integridade",
                "A operação viola uma regra do banco (registro duplicado ou em uso por outro registro).", null);
    }

    /** 401 - login com e-mail/senha incorretos. */
    @ExceptionHandler(NaoAutorizadoException.class)
    public ResponseEntity<ErroResponse> naoAutorizado(NaoAutorizadoException ex) {
        return resposta(HttpStatus.UNAUTHORIZED, "Não autorizado", ex.getMessage(), null);
    }

    /** 500 - qualquer falha inesperada (ex.: banco fora do ar). Não vaza detalhe interno. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> inesperado(Exception ex) {
        // Erros do próprio Spring MVC (URL inexistente = 404, método não permitido = 405 etc.)
        // já carregam o status correto: preservamos em vez de virar 500.
        if (ex instanceof org.springframework.web.ErrorResponse er) {
            HttpStatus status = HttpStatus.resolve(er.getStatusCode().value());
            String erro = status != null ? status.getReasonPhrase() : "Erro";
            return resposta(status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR, erro,
                    "Não foi possível processar a requisição (" + erro.toLowerCase() + ").", null);
        }
        log.error("Erro inesperado", ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente em instantes.", null);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String erro, String msg, Map<String, String> campos) {
        return ResponseEntity.status(status).body(ErroResponse.of(status.value(), erro, msg, campos));
    }
}
