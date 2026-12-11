package com.eclipsoft.consultacomprobantessri.lib.env;

public enum Ambiente {
    PRUEBAS("https://celcer.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline"),
    PRODUCCION("https://cel.sri.gob.ec/comprobantes-electronicos-ws/AutorizacionComprobantesOffline");

    private final String url;

    Ambiente(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
