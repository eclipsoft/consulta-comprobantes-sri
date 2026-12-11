package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Resultado de una autorización del SRI para un comprobante.
 *
 * <p>Un comprobante rechazado solo trae el {@code estado} y los {@code mensajes}; los demás
 * campos llegan en {@code null}.
 *
 * @param estado             estado informado por el SRI, por ejemplo {@code AUTORIZADO},
 *                           {@code NO AUTORIZADO} o {@code RECHAZADA}
 * @param numeroAutorizacion número de autorización; {@code null} si no fue autorizado
 * @param fechaAutorizacion  fecha y hora de la autorización, con su zona horaria; {@code null} si no fue autorizado
 * @param ambiente           ambiente que informa el SRI, con tilde: {@code PRODUCCIÓN} o {@code PRUEBAS};
 *                           {@code null} si no viene en la respuesta
 * @param comprobante        datos del comprobante autorizado; {@code null} si el SRI no lo incluye
 * @param mensajes           mensajes del SRI, por ejemplo los motivos de un rechazo; nunca {@code null}
 *                           y no se puede modificar
 */
public record Autorizacion(
        String estado,
        String numeroAutorizacion,
        OffsetDateTime fechaAutorizacion,
        String ambiente,
        Comprobante comprobante,
        List<Mensaje> mensajes
) {
    /**
     * Crea una autorización. Una lista de mensajes {@code null} se guarda como lista vacía.
     */
    public Autorizacion {
        mensajes = List.copyOf(Objects.requireNonNullElse(mensajes, List.of()));
    }

    /**
     * Indica si el SRI autorizó el comprobante.
     *
     * @return {@code true} si el estado es {@code AUTORIZADO}
     */
    public boolean esAutorizado() {
        return "AUTORIZADO".equalsIgnoreCase(estado);
    }
}
