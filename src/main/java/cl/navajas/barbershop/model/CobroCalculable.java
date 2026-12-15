package cl.navajas.barbershop.model;

/**
 * Todo lo que se cobra en la barbería debe saber calcular su monto.
 */
public interface CobroCalculable {

    // Monto en pesos chilenos (sin decimales)
    int calcularMonto();
}
