package sptech.school.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class LocalEstoqueNaoEncontradoException extends RuntimeException {

    public LocalEstoqueNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
