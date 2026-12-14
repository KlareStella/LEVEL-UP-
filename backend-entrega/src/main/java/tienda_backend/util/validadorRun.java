package tienda_backend.util;

/**
 * Validación de RUN chileno (sin puntos ni guion, dígito verificador incluido).
 * Es la misma regla (módulo 11) que usa el frontend en utilidades/validaciones.js.
 */
public final class validadorRun {

    private validadorRun() {
    }

    /** Quita espacios, puntos y guion y pasa a mayúsculas: "10.000.013-k" -> "10000013K". */
    public static String normalizar(String valor) {
        if (valor == null) {
            return null;
        }
        return valor.trim().replace(".", "").replace("-", "").toUpperCase();
    }

    /** Devuelve true si el texto tiene formato de RUN (6 a 8 dígitos + verificador) y el dígito es correcto. */
    public static boolean esValido(String valor) {
        String run = normalizar(valor);

        if (run == null || !run.matches("[0-9]{6,8}[0-9K]")) {
            return false;
        }

        String cuerpo = run.substring(0, run.length() - 1);
        int suma = 0;
        int multiplo = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = (multiplo == 7) ? 2 : multiplo + 1;
        }

        int resto = 11 - (suma % 11);
        String esperado = (resto == 11) ? "0" : (resto == 10) ? "K" : String.valueOf(resto);

        return run.endsWith(esperado);
    }
}
