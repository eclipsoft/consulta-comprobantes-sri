package com.eclipsoft.consultacomprobantessri.lib.dto;

/**
 * Comprador de una factura, tomado de {@code infoFactura}.
 *
 * @param tipoIdentificacion código del tipo de identificación según el catálogo del SRI,
 *                           por ejemplo {@code 04} (RUC), {@code 05} (cédula) o {@code 07} (consumidor final)
 * @param identificacion     número de identificación del comprador
 * @param razonSocial        razón social o nombre del comprador
 */
public record Comprador(
        String tipoIdentificacion,
        String identificacion,
        String razonSocial
) {
}
