package com.eclipsoft.consultacomprobantessri.lib.dto;

/**
 * Mensaje que el SRI adjunta a una autorización, por ejemplo el motivo de un rechazo.
 * Cualquiera de sus campos puede ser {@code null} si el SRI no lo envía.
 *
 * @param identificador        código del mensaje según el catálogo del SRI, por ejemplo {@code 80}
 * @param mensaje              descripción del mensaje
 * @param informacionAdicional detalle adicional del mensaje
 * @param tipo                 tipo de mensaje, por ejemplo {@code ERROR} o {@code ADVERTENCIA}
 */
public record Mensaje(String identificador, String mensaje, String informacionAdicional, String tipo) {
}
