package com.eclipsoft.consultacomprobantessri.lib.exception;

public class SriException extends RuntimeException {
    public SriException(String message) {
        super(message);
    }
    public SriException(String message, Throwable cause) {
        super(message, cause);
    }
}
