package co.piieel.ventas.service;

import co.piieel.ventas.exception.DatosInvalidosException;

/** Deja el celular en un solo formato, para reconocer a la misma clienta aunque lo escriba distinto. */
public final class Telefonos {

    private Telefonos() {
    }

    /** "+57 302 821-9417" y "3028219417" quedan iguales: 3028219417. */
    public static String normalizar(String telefono) {
        String numeros = telefono.replaceAll("\\D", "");
        if (numeros.length() == 12 && numeros.startsWith("57")) {
            numeros = numeros.substring(2);
        }
        if (numeros.length() < 7 || numeros.length() > 15) {
            throw new DatosInvalidosException("El celular no es válido");
        }
        return numeros;
    }
}
