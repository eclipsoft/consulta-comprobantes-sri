# consulta-comprobantes-sri

Librería Java para consultar comprobantes electrónicos autorizados por el SRI (Ecuador)
a partir de su **clave de acceso**, usando el servicio SOAP `AutorizacionComprobantesOffline`.

Devuelve el estado de la autorización, los mensajes del SRI y los datos principales del
comprobante: emisor, comprador, número, fecha de emisión e importe total. El XML original
del comprobante también queda disponible.

## Requisitos

- Java 21 o superior.

## Instalación

La librería se publica en **GitHub Packages**, en el repositorio privado de la organización
`eclipsoft`. Solo pueden descargarla las cuentas con acceso de lectura a ese repositorio.

### 1. Crea un token de GitHub

En GitHub, ve a *Settings → Developer settings → Personal access tokens → Tokens (classic)* y crea
un token con el permiso **`read:packages`**. Si la organización usa SSO, autoriza el token para
`eclipsoft` (*Configure SSO → Authorize*).

GitHub Packages exige token incluso para leer: no se puede descargar de forma anónima.

### 2. Configura `~/.m2/settings.xml`

```xml
<settings>
    <servers>
        <server>
            <id>github-eclipsoft</id>
            <username>TU_USUARIO_DE_GITHUB</username>
            <password>TU_TOKEN</password>
        </server>
    </servers>
</settings>
```

El token va en tu `settings.xml`, nunca en el `pom.xml` del proyecto.

### 3. Agrega el repositorio y la dependencia a tu `pom.xml`

El `<id>` del repositorio debe ser igual al `<id>` del `<server>` del paso anterior.

```xml
<repositories>
    <repository>
        <id>github-eclipsoft</id>
        <url>https://maven.pkg.github.com/eclipsoft/consulta-comprobantes-sri</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.eclipsoft</groupId>
        <artifactId>consulta-comprobantes-sri</artifactId>
        <version>1.0.3</version>
    </dependency>
</dependencies>
```

Junto con la librería se publican sus `-sources.jar` y `-javadoc.jar`, así que el IDE muestra
la documentación y el código fuente.

### En CI (GitHub Actions)

Un workflow de otro repositorio de `eclipsoft` puede leer el paquete con su `GITHUB_TOKEN`. Para
eso, en la página del paquete ve a *Package settings → Manage Actions access* y agrega ese
repositorio con rol *Read*.

## Publicar una versión nueva

1. Cambia `<version>` en el `pom.xml`. GitHub Packages no permite volver a publicar una versión que ya existe.
2. Haz commit y push a `main`.
3. Crea y sube un tag con el mismo número, sin `v`:
   ```bash
   git tag 1.0.4 && git push origin 1.0.4
   ```

El workflow `.github/workflows/publicar.yml` compila, ejecuta las pruebas y publica el paquete.
Si el tag no coincide con la versión del `pom.xml`, falla sin publicar nada.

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
