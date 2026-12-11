package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos principales de un comprobante electrónico autorizado.
 *
 * <p>El tipo, el número y el emisor se leen de todos los tipos de comprobante. El comprador,
 * la fecha de emisión y el importe total solo se leen de las <b>facturas</b> ({@code tipo}
 * {@code 01}); en los demás tipos (notas de crédito, retenciones, guías de remisión, etc.)
 * quedan en {@code null}. Para cualquier otro dato, usa el XML completo de {@link #xml()}.
 *
 * @param tipo            código del tipo de documento ({@code codDoc}): {@code 01} factura,
 *                        {@code 03} liquidación de compra, {@code 04} nota de crédito,
 *                        {@code 05} nota de débito, {@code 06} guía de remisión, {@code 07} retención
 * @param establecimiento código del establecimiento, por ejemplo {@code 001}
 * @param puntoEmision    código del punto de emisión, por ejemplo {@code 001}
 * @param secuencial      número secuencial de 9 dígitos
 * @param fechaEmision    fecha de emisión; {@code null} si no es una factura
 * @param emisor          quien emitió el comprobante; nunca {@code null}
 * @param comprador       comprador de la factura; {@code null} si no es una factura
 * @param importeTotal    importe total exactamente como lo emitió el SRI, sin redondear;
 *                        {@code null} si no es una factura. Para comparar montos usa
 *                        {@link BigDecimal#compareTo(BigDecimal)}, no {@code equals}
 * @param xml             el XML original del comprobante, completo
 */
public record Comprobante(
        String tipo,
        String establecimiento,
        String puntoEmision,
        String secuencial,
        LocalDate fechaEmision,
        Emisor emisor,
        Comprador comprador,
        BigDecimal importeTotal,
        String xml
) {
    /**
     * Número del comprobante con el formato con que se imprime.
     *
     * @return el número en formato {@code establecimiento-puntoEmision-secuencial},
     *         por ejemplo {@code 001-001-000000123}
     */
    public String numeroComprobante() {
        return String.format("%s-%s-%s", establecimiento, puntoEmision, secuencial);
    }
}
