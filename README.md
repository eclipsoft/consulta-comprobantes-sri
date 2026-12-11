# consulta-comprobantes-sri

[![JitPack](https://jitpack.io/v/eclipsoft/consulta-comprobantes-sri.svg)](https://jitpack.io/#eclipsoft/consulta-comprobantes-sri)
[![Javadoc](https://img.shields.io/badge/javadoc-1.0.2-blue)](https://javadoc.jitpack.io/com/github/eclipsoft/consulta-comprobantes-sri/1.0.2/javadoc/index.html)

Librería Java para consultar comprobantes electrónicos autorizados por el SRI (Ecuador)
a partir de su **clave de acceso**, usando el servicio SOAP `AutorizacionComprobantesOffline`.

Devuelve el estado de la autorización, los mensajes del SRI y los datos principales del
comprobante: emisor, comprador, número, fecha de emisión e importe total. El XML original
del comprobante también queda disponible.

## Requisitos

- Java 21 o superior.

## Instalación

La librería se publica con [JitPack](https://jitpack.io). Agrega el repositorio y la dependencia a tu `pom.xml`:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.eclipsoft</groupId>
        <artifactId>consulta-comprobantes-sri</artifactId>
        <version>1.0.2</version>
    </dependency>
</dependencies>
```

## Uso

```java
var consulta = new ConsultaComprobante(Ambiente.PRODUCCION);
ConsultaComprobanteRespuesta respuesta = consulta.consultarComprobante(claveAcceso);

if (!respuesta.existeAutorizacion()) {
    // La clave es válida, pero el SRI no tiene ningún comprobante con ella.
}

respuesta.autorizacionVigente().ifPresent(autorizacion -> {
    Comprobante comprobante = autorizacion.comprobante();
    System.out.println(comprobante.numeroComprobante());   // 001-001-000000001
    System.out.println(comprobante.emisor().razonSocial());
    System.out.println(comprobante.importeTotal());        // BigDecimal
});
```

También puedes indicar los timeouts de conexión y de lectura, en milisegundos:

```java
new ConsultaComprobante(Ambiente.PRUEBAS, 5000, 10000);
```

### Qué devuelve cada caso

| Caso | Resultado |
|---|---|
| Comprobante autorizado | `autorizacionVigente()` contiene la autorización con su `Comprobante` |
| Rechazado por el SRI | `autorizaciones()` contiene la autorización con su `estado` y sus `mensajes`; `autorizacionVigente()` está vacío |
| La clave no existe | `existeAutorizacion()` es `false` |
| Clave mal formada | `IllegalArgumentException`, antes de llamar al SRI (se valida la longitud y el dígito verificador) |
| Error de red o respuesta inválida | `SriException` |

### Tipos de comprobante

El emisor, el número y el tipo (`codDoc`) se leen de todos los comprobantes. El comprador, la
fecha de emisión y el importe total solo se leen de **facturas** (`codDoc` `01`); en los demás
tipos quedan en `null`. Para cualquier otro dato, usa `comprobante.xml()`.
