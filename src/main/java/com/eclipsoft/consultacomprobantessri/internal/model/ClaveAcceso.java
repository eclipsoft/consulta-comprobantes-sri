package com.eclipsoft.consultacomprobantessri.internal.model;

public record ClaveAcceso(String clave) {
    public ClaveAcceso {
        if (clave == null || clave.length() != 49) {
            throw new IllegalArgumentException("La clave de acceso debe tener exactamente 49 caracteres.");
        } else if (!clave.matches("\\d{49}")) {
            throw new IllegalArgumentException("La clave de acceso debe contener solo dígitos.");
        }
        validarDigitoVerificador(clave);
    }

    private static void validarDigitoVerificador(String clave) {
        char[] caracteres = clave.toCharArray();
        var sumatoria = 0;
        var factor = 2;

        for (int i = caracteres.length - 2; i >= 0; i--) {
            int digito = Character.getNumericValue(caracteres[i]);
            sumatoria += digito * factor;

            factor = (factor == 7) ? 2 : factor + 1;
        }

        int resultado = 11 - (sumatoria % 11);

        if (resultado == 11) {
            resultado = 0;
        } else if (resultado == 10) {
            resultado = 1;
        }
        int digitoVerificador = Character.getNumericValue(caracteres[caracteres.length - 1]);
        if (digitoVerificador != resultado) {
            throw new IllegalArgumentException("La clave de acceso no es válida según el dígito verificador.");
        }
    }
}
