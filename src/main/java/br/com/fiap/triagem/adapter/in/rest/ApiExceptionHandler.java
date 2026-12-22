package br.com.fiap.triagem.adapter.in.rest;

import br.com.fiap.triagem.application.port.out.EncounterNotFoundException;
import br.com.fiap.triagem.domain.model.InvalidEncounterTransitionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(EncounterNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError notFound(EncounterNotFoundException exception) {
        return new ApiError(exception.getMessage());
    }

    @ExceptionHandler(InvalidEncounterTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError invalidTransition() {
        return new ApiError("Não é possível alterar a situação do atendimento para o valor solicitado.");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidRequest(Exception exception) {
        return new ApiError("Requisição inválida. Verifique os campos e valores enviados.");
    }

    public record ApiError(String mensagem) {
    }
}
