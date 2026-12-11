package com.eclipsoft.consultacomprobantessri;

import com.eclipsoft.consultacomprobantessri.lib.ConsultaComprobante;
import com.eclipsoft.consultacomprobantessri.lib.dto.ConsultaComprobanteRespuesta;
import com.eclipsoft.consultacomprobantessri.lib.env.Ambiente;


public class Main {
    public static void main(String[] args) {
        // La clave se pasa como argumento para no dejar claves reales en el código fuente.
        if (args.length != 1) {
            System.err.println("Uso: Main <clave-de-acceso>");
            System.exit(1);
        }

        var consultaComprobante = new ConsultaComprobante(Ambiente.PRODUCCION);
        ConsultaComprobanteRespuesta respuesta = consultaComprobante.consultarComprobante(args[0]);
        System.out.println("Respuesta del SRI: " + respuesta);
    }
}
