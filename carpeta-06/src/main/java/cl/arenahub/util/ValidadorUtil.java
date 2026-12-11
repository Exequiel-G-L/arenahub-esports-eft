package cl.arenahub.util;

import cl.arenahub.exception.ValidacionException;

import java.util.regex.Pattern;

public final class ValidadorUtil {
    public static final int ANIO_MIN = 2020;
    public static final int ANIO_MAX = 2026;
    public static final int RONDAS_MIN = 1;
    public static final int RONDAS_MAX = 15;
    public static final int ELO_MIN = 0;
    public static final int ELO_MAX = 3000;
    public static final int INTEGRANTES_MIN = 5;
    public static final int INTEGRANTES_MAX = 7;
    public static final int DURACION_MIN = 10;
    public static final int DURACION_MAX = 45;

    private static final Pattern PATRON_RUT = Pattern.compile("^[0-9]{7,8}-[0-9K]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{9}$");
    private static final Pattern PATRON_CODIGO_INDIVIDUAL_EQUIPOS = Pattern.compile("^[A-Z]{3}[0-9]{3}$");
    private static final Pattern PATRON_CODIGO_RELAMPAGO = Pattern.compile("^[A-Z]{2}[0-9]{4}$");

    private ValidadorUtil() {
    }

    public static String normalizarRut(String rut) {
        if (rut == null) {
            return null;
        }
        String limpio = rut.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.contains("-") && limpio.length() >= 2) {
            limpio = limpio.substring(0, limpio.length() - 1) + "-" + limpio.substring(limpio.length() - 1);
        }
        return limpio;
    }

    public static void validarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("El RUT es obligatorio.");
        }
        String normalizado = normalizarRut(rut);
        if (!PATRON_RUT.matcher(normalizado).matches()) {
            throw new ValidacionException("El RUT \"" + rut + "\" no tiene un formato válido. "
                    + "Use el formato 12345678-5 (7 u 8 dígitos, guion y dígito verificador).");
        }
        String cuerpo = normalizado.substring(0, normalizado.length() - 2);
        char digitoIngresado = normalizado.charAt(normalizado.length() - 1);
        char digitoEsperado = calcularDigitoVerificador(cuerpo);
        if (digitoIngresado != digitoEsperado) {
            throw new ValidacionException("El RUT \"" + rut + "\" es inválido: el dígito verificador "
                    + "no corresponde (debería ser " + digitoEsperado + ").");
        }
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return Character.forDigit(resto, 10);
    }

    public static void validarTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new ValidacionException("El teléfono es obligatorio.");
        }
        if (!PATRON_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new ValidacionException("El teléfono \"" + telefono
                    + "\" es inválido: debe tener exactamente 9 dígitos numéricos (ej: 912345678).");
        }
    }

    public static void validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
    }

    public static void validarNoNulo(Object valor, String campo) {
        if (valor == null) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
    }

    public static void validarRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" debe estar entre " + minimo
                    + " y " + maximo + " (valor ingresado: " + valor + ").");
        }
    }

    public static void validarCodigoIndividualOEquipos(String codigo) {
        validarTextoObligatorio(codigo, "Código");
        if (!PATRON_CODIGO_INDIVIDUAL_EQUIPOS.matcher(codigo.trim()).matches()) {
            throw new ValidacionException("El código \"" + codigo + "\" es inválido: debe tener 3 letras "
                    + "mayúsculas seguidas de 3 números (ej: VAL101).");
        }
    }

    public static void validarCodigoRelampago(String codigo) {
        validarTextoObligatorio(codigo, "Código");
        if (!PATRON_CODIGO_RELAMPAGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException("El código \"" + codigo + "\" es inválido: debe tener 2 letras "
                    + "mayúsculas seguidas de 4 números (ej: RL2026).");
        }
    }
}
