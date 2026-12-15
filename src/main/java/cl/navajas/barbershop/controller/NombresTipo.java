package cl.navajas.barbershop.controller;

import javafx.util.StringConverter;

/**
 * Muestra nombres más claros en las listas de tipos, sin cambiar el valor interno.
 */
public class NombresTipo extends StringConverter<String> {

    @Override
    public String toString(String tipo) {
        if (tipo == null) {
            return "";
        }
        switch (tipo) {
            case "Corte":
                return "Corte (solo o combo)";
            case "Detalle":
                return "Barba, cejas o visos";
            case "Extra":
                return "Café o bebida";
            default:
                return tipo;
        }
    }

    @Override
    public String fromString(String texto) {
        return texto;   // no se usa: las listas no son editables
    }
}
