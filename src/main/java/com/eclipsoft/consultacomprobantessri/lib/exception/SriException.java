package com.eclipsoft.consultacomprobantessri.lib.exception;

/**
 * Error técnico al consultar el SRI: falla de red, timeout, código HTTP distinto de 200 o una
 * respuesta que no se puede interpretar.
 *
 * <p>No se lanza cuando el SRI rechaza un comprobante o cuando la clave no existe: esos casos se
 * informan en la respuesta. La causa original, si existe, está disponible en {@link #getCause()}.
 */
public class SriException extends RuntimeException {
    /**
     * Crea la excepción con un mensaje.
     *
     * @param message descripción del error
     */
    public SriException(String message) {
        super(message);
    }

    /**
     * Crea la excepción con un mensaje y la causa original.
     *
     * @param message descripción del error
     * @param cause   excepción que originó el error
     */
    public SriException(String message, Throwable cause) {
        super(message, cause);
    }
}
