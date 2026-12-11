package com.eclipsoft.consultacomprobantessri.lib;

import com.eclipsoft.consultacomprobantessri.internal.ParserRespuestaSri;
import com.eclipsoft.consultacomprobantessri.lib.dto.ConsultaComprobanteRespuesta;
import com.eclipsoft.consultacomprobantessri.lib.env.Ambiente;
import com.eclipsoft.consultacomprobantessri.internal.ServicioSRI;
import com.eclipsoft.consultacomprobantessri.internal.model.ClaveAcceso;
import com.eclipsoft.consultacomprobantessri.internal.model.ConfiguracionSri;
import com.eclipsoft.consultacomprobantessri.lib.exception.SriException;

import java.net.URI;

/**
 * Punto de entrada de la librería: consulta en el SRI la autorización de un comprobante
 * electrónico a partir de su clave de acceso.
 *
 * <p>Usa el servicio SOAP {@code AutorizacionComprobantesOffline} del ambiente indicado.
 * Una instancia es segura para usarse desde varios hilos y conviene reutilizarla, porque
 * mantiene un único cliente HTTP con sus conexiones.
 *
 * <pre>{@code
 * var consulta = new ConsultaComprobante(Ambiente.PRODUCCION);
 * var respuesta = consulta.consultarComprobante(claveAcceso);
 * respuesta.autorizacionVigente().ifPresent(a -> System.out.println(a.comprobante().importeTotal()));
 * }</pre>
 */
public class ConsultaComprobante {
    private final ServicioSRI servicioSRI;

    /**
     * Crea una consulta con los timeouts por defecto: 5 segundos para conectar y
     * 10 segundos para recibir la respuesta.
     *
     * @param ambiente ambiente del SRI al que se envían las consultas
     * @throws IllegalArgumentException si {@code ambiente} es {@code null}
     */
    public ConsultaComprobante(Ambiente ambiente) {
        this(ambiente, 5000, 10000);
    }

    /**
     * Crea una consulta con timeouts propios.
     *
     * @param ambiente            ambiente del SRI al que se envían las consultas
     * @param timeoutInMillis     tiempo máximo para establecer la conexión, en milisegundos
     * @param readTimeoutInMillis tiempo máximo para recibir la respuesta, en milisegundos
     * @throws IllegalArgumentException si {@code ambiente} es {@code null} o algún timeout no es positivo
     */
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

    /**
     * Consulta en el SRI el comprobante con la clave de acceso indicada.
     *
     * <p>La clave se valida antes de llamar al SRI: debe tener 49 dígitos y un dígito
     * verificador (módulo 11) correcto. Que el SRI rechace el comprobante o que la clave no
     * exista no son errores: se informan en la respuesta (ver {@link ConsultaComprobanteRespuesta}).
     *
     * @param claveAcceso clave de acceso de 49 dígitos
     * @return la respuesta del SRI; nunca {@code null}
     * @throws IllegalArgumentException si la clave es {@code null}, no tiene 49 dígitos o su
     *                                  dígito verificador no es válido
     * @throws SriException             si falla la comunicación con el SRI (red, timeout, código
     *                                  HTTP distinto de 200) o su respuesta no se puede interpretar
     */
    public ConsultaComprobanteRespuesta consultarComprobante(String claveAcceso) {
        var responseXml = servicioSRI.consultarComprobante(new ClaveAcceso(claveAcceso));
        return ParserRespuestaSri.parse(responseXml);
    }
}
