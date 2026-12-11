package com.eclipsoft.consultacomprobantessri.internal;

import com.eclipsoft.consultacomprobantessri.lib.dto.*;
import com.eclipsoft.consultacomprobantessri.lib.exception.SriException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ParserRespuestaSri {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /**
     * El ErrorHandler por defecto imprime "[Fatal Error] ..." en System.err antes de lanzar la excepción.
     * Una librería no debe escribir en la consola de quien la usa: los errores solo se propagan,
     * y parseXml los convierte en SriException.
     */
    private static final ErrorHandler ERRORES_COMO_EXCEPCION = new ErrorHandler() {
        @Override
        public void warning(SAXParseException e) {
            // Las advertencias no impiden leer el documento.
        }

        @Override
        public void error(SAXParseException e) throws SAXException {
            throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            throw e;
        }
    };

    private ParserRespuestaSri() {
    }

    public static ConsultaComprobanteRespuesta parse(String xml) {
        Document xmlDocument = parseXml(xml);
        NodeList respuestaAutorizacionTag = xmlDocument.getElementsByTagNameNS("*", "RespuestaAutorizacionComprobante");
        if (respuestaAutorizacionTag.getLength() > 0) {
            Element respuestaElement = (Element) respuestaAutorizacionTag.item(0);
            return parseRespuesta(respuestaElement);
        }

        throw new SriException("No se pudo encontrar la etiqueta 'RespuestaAutorizacionComprobante' en la respuesta del SRI.");
    }

    private static Document parseXml(String xml) {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();

        try {
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setNamespaceAware(true);
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setXIncludeAware(false);
            dbf.setExpandEntityReferences(false);

            var documentBuilder = dbf.newDocumentBuilder();
            documentBuilder.setErrorHandler(ERRORES_COMO_EXCEPCION);
            return documentBuilder.parse(new InputSource(new StringReader(Objects.requireNonNull(xml, "El XML de respuesta no puede ser nulo."))));
        } catch (SAXException | IOException | ParserConfigurationException e) {
            throw new SriException("La respuesta del SRI no es un XML válido: " + e.getMessage(), e);
        }
    }

    private static List<Element> children(Element parent, String tagName) {
        var children = parent.getChildNodes();
        List<Element> elements = new ArrayList<>();
        for (int i = 0; i < children.getLength(); i++) {
            var child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE && tagName.equals(child.getLocalName())) {
                elements.add((Element) child);
            }
        }
        return elements;
    }

    private static String getTextChild(Element parent, String tagName) {
        var children = children(parent, tagName);
        if (children.isEmpty()) {
            return null;
        }
        return children.getFirst()
                .getTextContent();
    }

    private static Mensaje parseMensaje(Element mensajeElement) {
        String identificador = getTextChild(mensajeElement, "identificador");
        String mensaje = getTextChild(mensajeElement, "mensaje");
        String tipo = getTextChild(mensajeElement, "tipo");
        String informacionAdicional = getTextChild(mensajeElement, "informacionAdicional");

        return new Mensaje(identificador, mensaje, informacionAdicional, tipo);
    }

    private static Autorizacion parseAutorizacion(Element autorizacionElement) {
        String estado = getTextChild(autorizacionElement, "estado");
        String numeroAutorizacion = getTextChild(autorizacionElement, "numeroAutorizacion");
        String fechaAutorizacionStr = getTextChild(autorizacionElement, "fechaAutorizacion");
        String ambiente = getTextChild(autorizacionElement, "ambiente");
        String comprobanteXml = getTextChild(autorizacionElement, "comprobante");
        Comprobante comprobante = comprobanteXml != null
                ? parseComprobante(comprobanteXml)
                : null;

        List<Mensaje> mensajes = new ArrayList<>();
        var mensajesElements = children(autorizacionElement, "mensajes");
        if (!mensajesElements.isEmpty()) {
            var mensajeElements = children(mensajesElements.getFirst(), "mensaje");
            for (var mensajeElement : mensajeElements) {
                mensajes.add(parseMensaje(mensajeElement));
            }
        }

        return new Autorizacion(
                estado,
                numeroAutorizacion,
                parseFechaAutorizacion(fechaAutorizacionStr),
                ambiente,
                comprobante,
                mensajes
        );
    }

    private static ConsultaComprobanteRespuesta parseRespuesta(Element respuestaElement) {
        String claveAccesoConsultada = getTextChild(respuestaElement, "claveAccesoConsultada");

        List<Autorizacion> autorizaciones = new ArrayList<>();
        var autorizacionesElements = children(respuestaElement, "autorizaciones");
        if (!autorizacionesElements.isEmpty()) {
            var autorizacionElements = children(autorizacionesElements.getFirst(), "autorizacion");
            for (var autorizacionElement : autorizacionElements) {
                autorizaciones.add(parseAutorizacion(autorizacionElement));
            }
        }

        return new ConsultaComprobanteRespuesta(claveAccesoConsultada, autorizaciones);
    }

    private static Comprobante parseComprobante(String comprobanteXml) {
        Document doc = parseXml(comprobanteXml);
        Element comprobanteElement = doc.getDocumentElement();
        Element infoTributariaElement = children(comprobanteElement, "infoTributaria").stream()
                .findFirst()
                .orElseThrow(() -> new SriException("No se pudo encontrar la etiqueta 'infoTributaria' en el comprobante XML."));

        Element infoFacturaElement = children(comprobanteElement, "infoFactura").stream()
                .findFirst()
                .orElse(null);
        // Información tributaria
        String establecimiento = getTextChild(infoTributariaElement, "estab");
        String puntoEmision = getTextChild(infoTributariaElement, "ptoEmi");
        String secuencial = getTextChild(infoTributariaElement, "secuencial");
        String tipo = getTextChild(infoTributariaElement, "codDoc");

        Emisor emisor = parseEmisor(infoTributariaElement);

        // Información de la factura
        Comprador comprador = null;
        LocalDate fechaEmision = null;
        BigDecimal importeTotal = null;
        if (infoFacturaElement != null) {
            comprador = parseComprador(infoFacturaElement);
            fechaEmision = parseFechaEmision(getTextChild(infoFacturaElement, "fechaEmision"));
            importeTotal = getImporteTotal(infoFacturaElement);
        }

        return new Comprobante(tipo, establecimiento, puntoEmision, secuencial, fechaEmision, emisor, comprador, importeTotal, comprobanteXml);
    }

    private static BigDecimal getImporteTotal(Element infoFacturaElement) {
        BigDecimal importeTotal;
        String importeTotalStr = getTextChild(infoFacturaElement, "importeTotal");
        if (importeTotalStr == null || importeTotalStr.isBlank()) {
            throw new SriException("El valor de 'importeTotal' no puede ser nulo o vacío.");
        }

        try {
            importeTotal = new BigDecimal(importeTotalStr.strip());
        } catch (NumberFormatException e) {
            throw new SriException("El valor de 'importeTotal' no es un número válido.", e);
        }
        return importeTotal;
    }

    private static Emisor parseEmisor(Element infoTributariaElement) {
        String razonSocial = getTextChild(infoTributariaElement, "razonSocial");
        String nombreComercial = getTextChild(infoTributariaElement, "nombreComercial");
        String ruc = getTextChild(infoTributariaElement, "ruc");
        String dirMatriz = getTextChild(infoTributariaElement, "dirMatriz");

        return new Emisor(ruc, razonSocial, nombreComercial, dirMatriz);
    }

    private static Comprador parseComprador(Element infoFacturaElement) {
        String tipoIdentificacionComprador = getTextChild(infoFacturaElement, "tipoIdentificacionComprador");
        String razonSocialComprador = getTextChild(infoFacturaElement, "razonSocialComprador");
        String identificacionComprador = getTextChild(infoFacturaElement, "identificacionComprador");

        return new Comprador(tipoIdentificacionComprador, identificacionComprador, razonSocialComprador);
    }

    private static LocalDate parseFechaEmision(String fechaEmisionStr) {
        if (fechaEmisionStr == null || fechaEmisionStr.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(fechaEmisionStr.strip(), DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new SriException("Error al parsear la fecha de emisión: " + fechaEmisionStr, ex);
        }
    }

    private static OffsetDateTime parseFechaAutorizacion(String fechaAutorizacionStr) {
        if (fechaAutorizacionStr == null || fechaAutorizacionStr.isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(fechaAutorizacionStr.strip());
        } catch (DateTimeParseException ex) {
            throw new SriException("Error al parsear la fecha de autorización: " + fechaAutorizacionStr, ex);
        }
    }
}
