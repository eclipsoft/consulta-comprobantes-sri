package com.eclipsoft.consultacomprobantessri.internal.model;

import java.net.URI;


public record ConfiguracionSri(URI url, int timeout, int readTimeout) {
    public ConfiguracionSri {
        if (url == null) {
            throw new IllegalArgumentException("La URL no puede ser nula.");
        }
        else if (!isValidScheme(url.getScheme())) {
            throw new IllegalArgumentException("La URL debe tener un esquema válido (http o https).");
        }
        else if (url.getHost() == null || url.getHost().isEmpty()) {
            throw new IllegalArgumentException("La URL debe tener un host válido.");
        }

        if (timeout <= 0) {
            throw new IllegalArgumentException("El timeout debe ser un valor positivo.");
        }

        if (readTimeout <= 0) {
            throw new IllegalArgumentException("El readTimeout debe ser un valor positivo.");
        }
    }

    private static boolean isValidScheme(String scheme) {
        return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
    }
}
