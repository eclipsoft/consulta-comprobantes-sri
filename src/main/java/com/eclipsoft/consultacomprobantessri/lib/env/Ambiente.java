package com.eclipsoft.consultacomprobantessri.lib.env;

/**
 * Ambiente del SRI al que se envían las consultas.
 *
 * <p>Una clave de acceso solo existe en el ambiente en que se emitió: el dígito 24 de la clave
 * indica cuál es ({@code 1} pruebas, {@code 2} producción). Una clave de producción consultada
 * en el ambiente de pruebas, o al revés, no se encontrará.
 */
public enum Ambiente {
    /** Ambiente de pruebas del SRI ({@code celcer.sri.gob.ec}). */
    PRUEBAS("https://celcer.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline"),
    /** Ambiente de producción del SRI ({@code cel.sri.gob.ec}). */
    PRODUCCION("https://cel.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline");

    private final String url;

    Ambiente(String url) {
        this.url = url;
    }

    /**
     * Devuelve la URL del servicio de autorización de este ambiente.
     *
     * @return la URL del endpoint SOAP {@code AutorizacionComprobantesOffline}
     */
    public String getUrl() {
        return url;
    }
}
