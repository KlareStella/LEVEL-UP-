package tienda_backend.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class validadorRunTest {

    @Test
    void aceptaRunConDigitoVerificadorCorrecto() {
        assertTrue(validadorRun.esValido("10000013K"));
        assertTrue(validadorRun.esValido("123456785"));
    }

    @Test
    void aceptaRunConPuntosGuionYMinuscula() {
        assertTrue(validadorRun.esValido("10.000.013-k"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(validadorRun.esValido("123456780"));
    }

    @Test
    void rechazaFormatoInvalido() {
        assertFalse(validadorRun.esValido(null));
        assertFalse(validadorRun.esValido(""));
        assertFalse(validadorRun.esValido("abc"));
        assertFalse(validadorRun.esValido("12345"));
    }

    @Test
    void normalizaElTexto() {
        assertEquals("10000013K", validadorRun.normalizar(" 10.000.013-k "));
    }
}
