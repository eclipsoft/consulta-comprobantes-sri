package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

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
    public String numeroComprobante() {
        return String.format("%s-%s-%s", establecimiento, puntoEmision, secuencial);
    }
}
