package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record ConsultaComprobanteRespuesta(
        String claveAccesoConsultada,
        List<Autorizacion> autorizaciones
) {
    public ConsultaComprobanteRespuesta {
        autorizaciones = List.copyOf(Objects.requireNonNullElse(autorizaciones, List.of()));
    }

    public boolean existeAutorizacion() {
        return !autorizaciones.isEmpty();
    }

    public Optional<Autorizacion> autorizacionVigente() {
        for (Autorizacion autorizacion : autorizaciones) {
            if (autorizacion.esAutorizado()) {
                return Optional.of(autorizacion);
            }
        }
        return Optional.empty();
    }
}