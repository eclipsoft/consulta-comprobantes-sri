package com.eclipsoft.consultacomprobantessri.lib.dto;

/**
 * Emisor de un comprobante, tomado de {@code infoTributaria}.
 *
 * @param ruc             RUC del emisor, 13 dígitos
 * @param razonSocial     razón social del emisor
 * @param nombreComercial nombre comercial; {@code null} si el emisor no lo declaró
 * @param direccionMatriz dirección de la matriz del emisor
 */
public record Emisor(
        String ruc,
        String razonSocial,
        String nombreComercial,
        String direccionMatriz
) {
}
