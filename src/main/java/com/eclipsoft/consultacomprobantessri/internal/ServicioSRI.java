package com.eclipsoft.consultacomprobantessri.internal;

import com.eclipsoft.consultacomprobantessri.internal.model.ClaveAcceso;
import com.eclipsoft.consultacomprobantessri.internal.model.ConfiguracionSri;
import com.eclipsoft.consultacomprobantessri.lib.exception.SriException;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

public class ServicioSRI {
    private static final Logger LOGGER = Logger.getLogger(ServicioSRI.class.getName());
    private static final String SOAP_BODY_TEMPLATE = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ec="http://ec.gob.sri.ws.autorizacion">
                <soapenv:Header/>
                <soapenv:Body>
                    <ec:autorizacionComprobante>
                        <claveAccesoComprobante>%s</claveAccesoComprobante>
                    </ec:autorizacionComprobante>
                </soapenv:Body>
            </soapenv:Envelope>
            """;
    private final HttpClient httpClient;
    private final ConfiguracionSri config;

    public ServicioSRI(ConfiguracionSri config) {
        if (config == null) {
            throw new IllegalArgumentException("ConfiguracionSri no puede ser nulo.");
        }
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.timeout()))
                .build();
    }

    public String consultarComprobante(ClaveAcceso claveAcceso) {
        LOGGER.info("Iniciando consulta de comprobante con clave de acceso: " + claveAcceso.clave());
        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(SOAP_BODY_TEMPLATE.formatted(claveAcceso.clave())))
                .header("Content-Type", "text/xml; charset=utf-8")
                .header("SOAPAction", "")
                .timeout(Duration.ofMillis(config.readTimeout()))
                .uri(config.url())
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SriException("La consulta fue interrumpida: " + e.getMessage(), e);
        } catch(IOException ex) {
            throw new SriException("Error al consultar el comprobante: " + ex.getMessage(), ex);
        }

        if (response.statusCode() != 200) {
            String respuesta = response.body();
            throw new SriException("Error al consultar el comprobante: Código de estado HTTP " + response.statusCode() + ". Respuesta: " + respuesta);
        }
        return response.body();
    }
}
