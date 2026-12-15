package cl.navajas.barbershop.controller;

import cl.navajas.barbershop.model.ServicioCorte;
import javafx.util.StringConverter;

/**
 * Muestra el texto claro de cada adicional ("Solo corte", "Corte + barba"...)
 * sin cambiar el valor interno que se guarda ("Ninguno", "Barba", "Cejas").
 */
public class NombresAdicional extends StringConverter<String> {

    @Override
    public String toString(String adicional) {
        return ServicioCorte.textoAdicional(adicional);
    }

    @Override
    public String fromString(String texto) {
        return texto;   // no se usa: la lista no es editable
    }
}
