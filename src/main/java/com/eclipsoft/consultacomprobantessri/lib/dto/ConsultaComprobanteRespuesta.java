package com.eclipsoft.consultacomprobantessri.lib.dto;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Respuesta del SRI a la consulta de una clave de acceso.
 *
 * <p>Los tres resultados posibles se distinguen así:
 * <ul>
 *   <li><b>Autorizado:</b> {@link #autorizacionVigente()} contiene la autorización con su comprobante.</li>
 *   <li><b>Rechazado o no autorizado:</b> {@link #autorizaciones()} contiene la autorización con su
 *       estado y sus mensajes, pero {@link #autorizacionVigente()} está vacío.</li>
 *   <li><b>La clave no existe en el SRI:</b> {@link #existeAutorizacion()} devuelve {@code false}.</li>
 * </ul>
 *
 * @param claveAccesoConsultada clave de acceso que consultó el SRI
 * @param autorizaciones        autorizaciones registradas para la clave, en el orden en que las
 *                              devuelve el SRI; nunca {@code null} y no se puede modificar
 */
public record ConsultaComprobanteRespuesta(
        String claveAccesoConsultada,
        List<Autorizacion> autorizaciones
) {
    /**
     * Crea una respuesta. Una lista de autorizaciones {@code null} se guarda como lista vacía.
     */
    public ConsultaComprobanteRespuesta {
        autorizaciones = List.copyOf(Objects.requireNonNullElse(autorizaciones, List.of()));
    }

    /**
     * Indica si el SRI tiene alguna autorización para la clave, sea cual sea su estado.
     *
     * @return {@code false} si la clave no corresponde a ningún comprobante en el SRI
     */
    public boolean existeAutorizacion() {
        return !autorizaciones.isEmpty();
    }

    /**
     * Devuelve la autorización con estado {@code AUTORIZADO}, si existe.
     *
     * <p>Una misma clave puede tener varias autorizaciones, por ejemplo un intento rechazado
     * y luego uno autorizado; este método devuelve la primera que está autorizada.
     *
     * @return la autorización vigente, o vacío si el comprobante no está autorizado
     */
    public Optional<Autorizacion> autorizacionVigente() {
        for (Autorizacion autorizacion : autorizaciones) {
            if (autorizacion.esAutorizado()) {
                return Optional.of(autorizacion);
            }
        }
        return Optional.empty();
    }
}
