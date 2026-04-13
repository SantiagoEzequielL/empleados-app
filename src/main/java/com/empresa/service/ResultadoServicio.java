package com.empresa.service;

import java.util.Collections;
import java.util.List;

/**
 * Encapsula el resultado de una operación de servicio.
 * Permite retornar éxito con datos o fallo con lista de errores
 * sin usar excepciones para controlar flujo de negocio.
 *
 * @param <T> tipo del valor retornado en caso de éxito.
 */
public class ResultadoServicio<T> {

    private final boolean exitoso;
    private final T valor;
    private final List<String> errores;

    private ResultadoServicio(boolean exitoso, T valor, List<String> errores) {
        this.exitoso = exitoso;
        this.valor   = valor;
        this.errores = errores;
    }

    /** Crea un resultado exitoso con el valor dado. */
    public static <T> ResultadoServicio<T> exito(T valor) {
        return new ResultadoServicio<>(true, valor, Collections.emptyList());
    }

    /** Crea un resultado fallido con la lista de errores de validación. */
    public static <T> ResultadoServicio<T> fallo(List<String> errores) {
        return new ResultadoServicio<>(false, null, Collections.unmodifiableList(errores));
    }

    public boolean isExitoso()      { return exitoso; }
    public T getValor()             { return valor; }
    public List<String> getErrores(){ return errores; }
}

