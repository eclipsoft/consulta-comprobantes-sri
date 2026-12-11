package com.eclipsoft.consultacomprobantessri.internal;

import com.eclipsoft.consultacomprobantessri.lib.dto.Autorizacion;
import com.eclipsoft.consultacomprobantessri.lib.dto.Comprobante;
import com.eclipsoft.consultacomprobantessri.lib.dto.ConsultaComprobanteRespuesta;
import com.eclipsoft.consultacomprobantessri.lib.dto.Mensaje;
import com.eclipsoft.consultacomprobantessri.lib.exception.SriException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ParserRespuestaSriTest {

    private static final String SOBRE = """
            <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>\
            <ns2:autorizacionComprobanteResponse xmlns:ns2="http://ec.gob.sri.ws.autorizacion">\
            <RespuestaAutorizacionComprobante>\
            <claveAccesoConsultada>0512202601179141513200120610500009149618765432119</claveAccesoConsultada>\
            <autorizaciones><autorizacion><estado>AUTORIZADO</estado>\
            <fechaAutorizacion>2026-12-05T20:05:06-05:00</fechaAutorizacion>\
            <comprobante>%s</comprobante><mensajes/></autorizacion></autorizaciones>\
            </RespuestaAutorizacionComprobante></ns2:autorizacionComprobanteResponse></soap:Body></soap:Envelope>""";

    @Nested
    class RespuestaAutorizada {

        private final ConsultaComprobanteRespuesta respuesta = ParserRespuestaSri.parse(leer("/respuesta-autorizado.xml"));

        @Test
        void leeLosDatosDeLaAutorizacion() {
            assertEquals("0512202601179141513200120610500009149618765432119", respuesta.claveAccesoConsultada());
            assertTrue(respuesta.existeAutorizacion());
            assertEquals(1, respuesta.autorizaciones().size());

            Autorizacion autorizacion = respuesta.autorizacionVigente().orElseThrow();
            assertTrue(autorizacion.esAutorizado());
            assertEquals("0512202601179141513200120610500009149618765432119", autorizacion.numeroAutorizacion());
            assertEquals(OffsetDateTime.parse("2026-12-05T20:05:06-05:00"), autorizacion.fechaAutorizacion());
            assertTrue(autorizacion.mensajes().isEmpty(), "<mensajes/> vacío debe dar lista vacía, no null");
        }

        @Test
        void conservaTildesDelAmbiente() {
            // Protege contra problemas de codificación al leer la respuesta.
            assertEquals("PRODUCCIÓN", autorizacion().ambiente());
        }

        @Test
        void leeElTipoDeDocumentoDesdeCodDocYNoDesdeTipoEmision() {
            // tipoEmision vale "1"; codDoc vale "01". Antes se leía el campo equivocado.
            assertEquals("01", comprobante().tipo());
        }

        @Test
        void armaElNumeroDelComprobante() {
            assertEquals("061", comprobante().establecimiento());
            assertEquals("050", comprobante().puntoEmision());
            assertEquals("000914961", comprobante().secuencial());
            assertEquals("061-050-000914961", comprobante().numeroComprobante());
        }

        @Test
        void leeLaFechaDeEmisionEnFormatoDdMmYyyy() {
            // Con "dd/MM/yyyy" + STRICT esto fallaba; debe ser "uuuu".
            assertEquals(LocalDate.of(2026, 12, 5), comprobante().fechaEmision());
        }

        @Test
        void leeElImporteSinRedondearNiPasarPorDouble() {
            // compareTo ignora la escala: 4.99 y 4.990 son el mismo monto.
            assertEquals(0, new BigDecimal("4.99").compareTo(comprobante().importeTotal()));
        }

        @Test
        void leeElEmisorDesdeInfoTributaria() {
            var emisor = comprobante().emisor();
            assertEquals("1791415132001", emisor.ruc());
            assertEquals("INT FOOD SERVICES CORP SA", emisor.razonSocial());
            assertEquals("KENTUCKY FRIED CHICKEN", emisor.nombreComercial());
            assertEquals("PICHINCHA / QUITO / INAQUITO / COREA 126 Y AV. AMAZONAS", emisor.direccionMatriz());
        }

        @Test
        void leeElCompradorDesdeInfoFactura() {
            var comprador = comprobante().comprador();
            assertEquals("04", comprador.tipoIdentificacion());
            assertEquals("9999999999001", comprador.identificacion());
            assertEquals("CLIENTE DE PRUEBA", comprador.razonSocial());
        }

        @Test
        void conservaElXmlOriginalConSusEtiquetas() {
            // getTextContent() sobre <factura> perdía las etiquetas.
            String xml = comprobante().xml();
            assertTrue(xml.startsWith("<?xml"), "El XML debe empezar con la declaración, no con texto plano");
            assertTrue(xml.contains("<infoTributaria>"));
            assertTrue(xml.endsWith("</factura>"));
        }

        private Autorizacion autorizacion() {
            return respuesta.autorizacionVigente().orElseThrow();
        }

        private Comprobante comprobante() {
            return autorizacion().comprobante();
        }
    }

    @Nested
    class RespuestaRechazada {

        private final ConsultaComprobanteRespuesta respuesta = ParserRespuestaSri.parse(leer("/respuesta-rechazada.xml"));

        @Test
        void leeLaAutorizacionRechazadaSinFallarPorLosCamposAusentes() {
            // Sin numeroComprobantes, fechaAutorizacion ni comprobante: no debe lanzar excepción.
            assertEquals("3111202601179204950400120690510003794318765432113", respuesta.claveAccesoConsultada());
            assertEquals(1, respuesta.autorizaciones().size());

            Autorizacion autorizacion = respuesta.autorizaciones().getFirst();
            assertEquals("RECHAZADA", autorizacion.estado());
            assertFalse(autorizacion.esAutorizado());
            assertNull(autorizacion.numeroAutorizacion());
            assertNull(autorizacion.fechaAutorizacion());
            assertNull(autorizacion.comprobante());
            assertTrue(respuesta.autorizacionVigente().isEmpty());
        }

        @Test
        void noConfundeElContenedorMensajeConElCampoMensaje() {
            // <mensaje><mensaje>...</mensaje></mensaje>: debe haber UN solo mensaje.
            assertEquals(1, respuesta.autorizaciones().getFirst().mensajes().size());
        }

        @Test
        void asignaCadaCampoDelMensajeEnSuLugar() {
            // Antes tipo e informacionAdicional estaban invertidos.
            Mensaje mensaje = respuesta.autorizaciones().getFirst().mensajes().getFirst();
            assertEquals("80", mensaje.identificador());
            assertEquals("ERROR EN LA ESTRUCTURA DE LA CLAVE DE ACCESO", mensaje.mensaje());
            assertTrue(mensaje.informacionAdicional().startsWith("Error al consultar la clave acceso"));
            assertNull(mensaje.tipo());
        }
    }

    @Nested
    class RespuestaNoExiste {

        @Test
        void devuelveListaVaciaSinAutorizaciones() {
            var respuesta = ParserRespuestaSri.parse(leer("/respuesta-no-existe.xml"));

            assertEquals("0111202601179204950400120690510003794311234567817", respuesta.claveAccesoConsultada());
            assertFalse(respuesta.existeAutorizacion());
            assertTrue(respuesta.autorizaciones().isEmpty());
            assertTrue(respuesta.autorizacionVigente().isEmpty());
        }
    }

    @Nested
    class ComprobantesQueNoSonFactura {

        @Test
        void dejaCompradorFechaEImporteEnNullSiNoHayInfoFactura() {
            // Una retención (07) no tiene infoFactura: no es un error, es un tipo no soportado.
            String retencion = escapar("""
                    <?xml version="1.0" encoding="UTF-8"?><comprobanteRetencion id="comprobante" version="2.0.0">\
                    <infoTributaria><razonSocial>EMISOR SA</razonSocial><ruc>1790000000001</ruc>\
                    <codDoc>07</codDoc><estab>001</estab><ptoEmi>001</ptoEmi><secuencial>000000001</secuencial>\
                    <dirMatriz>QUITO</dirMatriz></infoTributaria>\
                    <infoCompRetencion><fechaEmision>01/12/2026</fechaEmision></infoCompRetencion>\
                    </comprobanteRetencion>""");

            Comprobante comprobante = ParserRespuestaSri.parse(SOBRE.formatted(retencion))
                    .autorizacionVigente().orElseThrow().comprobante();

            assertEquals("07", comprobante.tipo());
            assertEquals("1790000000001", comprobante.emisor().ruc());
            assertNull(comprobante.comprador());
            assertNull(comprobante.fechaEmision());
            assertNull(comprobante.importeTotal());
        }
    }

    @Nested
    class ErroresDeFormato {

        @Test
        void rechazaXmlMalFormado() {
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse("<esto no es xml"));
        }

        @Test
        void rechazaXmlSinRespuestaDeAutorizacion() {
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse("<otraCosa/>"));
        }

        @Test
        void rechazaXmlConDoctypeParaEvitarXxe() {
            String xxe = """
                    <?xml version="1.0"?>
                    <!DOCTYPE foo [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>
                    <RespuestaAutorizacionComprobante><claveAccesoConsultada>&xxe;</claveAccesoConsultada></RespuestaAutorizacionComprobante>
                    """;
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse(xxe));
        }

        @Test
        void rechazaComprobanteSinInfoTributaria() {
            String sinInfoTributaria = escapar("<factura><infoFactura/></factura>");
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse(SOBRE.formatted(sinInfoTributaria)));
        }

        @Test
        void rechazaFechaDeEmisionInexistente() {
            // 31/11 no existe: STRICT no debe "corregirlo" a 01/12.
            String factura = escapar(facturaCon("31/11/2026", "4.99"));
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse(SOBRE.formatted(factura)));
        }

        @Test
        void rechazaImporteQueNoEsNumero() {
            String factura = escapar(facturaCon("05/12/2026", "cuatro"));
            assertThrows(SriException.class, () -> ParserRespuestaSri.parse(SOBRE.formatted(factura)));
        }

        @Test
        void rechazaXmlNulo() {
            assertThrows(NullPointerException.class, () -> ParserRespuestaSri.parse(null));
        }

        private String facturaCon(String fechaEmision, String importeTotal) {
            return """
                    <factura><infoTributaria><ruc>1790000000001</ruc><codDoc>01</codDoc>\
                    <estab>001</estab><ptoEmi>001</ptoEmi><secuencial>000000001</secuencial></infoTributaria>\
                    <infoFactura><fechaEmision>%s</fechaEmision><importeTotal>%s</importeTotal></infoFactura>\
                    </factura>""".formatted(fechaEmision, importeTotal);
        }
    }

    /** Escapa un XML para meterlo como texto dentro de &lt;comprobante&gt;, igual que hace el SRI. */
    private static String escapar(String xml) {
        return xml.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String leer(String recurso) {
        try (InputStream stream = ParserRespuestaSriTest.class.getResourceAsStream(recurso)) {
            if (stream == null) {
                throw new IllegalStateException("No existe el recurso de prueba " + recurso);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
