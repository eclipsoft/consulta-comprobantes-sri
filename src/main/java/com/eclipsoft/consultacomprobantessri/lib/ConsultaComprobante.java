package com.eclipsoft.consultacomprobantessri.lib;

import com.eclipsoft.consultacomprobantessri.internal.ParserRespuestaSri;
import com.eclipsoft.consultacomprobantessri.lib.dto.ConsultaComprobanteRespuesta;
import com.eclipsoft.consultacomprobantessri.lib.env.Ambiente;
import com.eclipsoft.consultacomprobantessri.internal.ServicioSRI;
import com.eclipsoft.consultacomprobantessri.internal.model.ClaveAcceso;
import com.eclipsoft.consultacomprobantessri.internal.model.ConfiguracionSri;

import java.net.URI;

public class ConsultaComprobante {
    private final ServicioSRI servicioSRI;

    public ConsultaComprobante(Ambiente ambiente) {
        this(ambiente, 5000, 10000);
    }

    public ConsultaComprobante(Ambiente ambiente, int timeoutInMillis, int readTimeoutInMillis) {
        if (ambiente == null) {
            throw new IllegalArgumentException("Ambiente no puede ser nulo.");
        }

        this.servicioSRI = new ServicioSRI(
            new ConfiguracionSri(
                URI.create(ambiente.getUrl()),
                timeoutInMillis,
                readTimeoutInMillis
            )
        );
    }

    public ConsultaComprobanteRespuesta consultarComprobante(String claveAcceso) {
        var responseXml = servicioSRI.consultarComprobante(new ClaveAcceso(claveAcceso));
        return ParserRespuestaSri.parse(responseXml);
    }
}
