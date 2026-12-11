package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

public record Autorizacion(
        String estado,
        String numeroAutorizacion,
        OffsetDateTime fechaAutorizacion,
        String ambiente,
        Comprobante comprobante,
        List<Mensaje> mensajes
) {
    public Autorizacion {
        mensajes = List.copyOf(Objects.requireNonNullElse(mensajes, List.of()));
    }

    public boolean esAutorizado() {
        return "AUTORIZADO".equalsIgnoreCase(estado);
    }
}