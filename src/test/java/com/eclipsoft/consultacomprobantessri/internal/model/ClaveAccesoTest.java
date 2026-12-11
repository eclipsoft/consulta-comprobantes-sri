package com.eclipsoft.consultacomprobantessri.internal.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ClaveAccesoTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "0512202601179141513200120610500009149618765432119", // dígito 9
            "0111202601179204950400120690510003794318765432112", // dígito 2 (el algoritmo 3-1 la rechazaba)
            "3111202601179204950400120690510003794318765432113", // dígito 3 (el algoritmo 3-1 la rechazaba)
            "0111202601179204950400120690510003794311234567817"  // dígito 7
    })
    void aceptaClavesConDigitoVerificadorCorrecto(String clave) {
        assertEquals(clave, new ClaveAcceso(clave).clave());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0512202601179141513200120610500009149618765432118", // debería terminar en 9
            "0111202601179204950400120690510003794318765432110", // debería terminar en 2
            "3111202601179204950400120690510003794318765432112"  // debería terminar en 3
    })
    void rechazaClavesConDigitoVerificadorIncorrecto(String clave) {
        assertThrows(IllegalArgumentException.class, () -> new ClaveAcceso(clave));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "",
            "051220260117914151320012061050000914961876543211",   // 48 dígitos
            "05122026011791415132001206105000091496187654321190", // 50 dígitos
            "05122026011791415132001206105000091496187654321A9"   // contiene una letra
    })
    void rechazaClavesMalFormadas(String clave) {
        assertThrows(IllegalArgumentException.class, () -> new ClaveAcceso(clave));
    }

    @Test
    void rechazaXmlDentroDeLaClave() {
        // La clave se inserta en el sobre SOAP: nada que no sean dígitos debe pasar,
        // aunque tenga exactamente 49 caracteres (28 de XML + 21 dígitos).
        String inyeccion = "</claveAccesoComprobante><x>" + "0".repeat(21);
        assertEquals(49, inyeccion.length());
        assertThrows(IllegalArgumentException.class, () -> new ClaveAcceso(inyeccion));
    }
}
