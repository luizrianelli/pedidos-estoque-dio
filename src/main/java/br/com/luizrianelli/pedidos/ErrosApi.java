package br.com.luizrianelli.pedidos;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
class ErrosApi {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> regraDeNegocio(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).body(Map.of("mensagem", erro.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> validacao(MethodArgumentNotValidException erro) {
        var campo = erro.getBindingResult().getFieldError();
        String mensagem = campo == null ? "Dados inválidos."
                : campo.getField() + " " + campo.getDefaultMessage();
        return ResponseEntity.badRequest().body(Map.of("mensagem", mensagem));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> formato() {
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Confira o formato dos dados enviados."));
    }
}
