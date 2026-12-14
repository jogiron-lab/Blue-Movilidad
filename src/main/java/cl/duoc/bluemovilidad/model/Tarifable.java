package cl.duoc.bluemovilidad.model;

/**
 * Contrato para servicios de transporte que calculan su tarifa por pasajero,
 * recaudación estimada y generan un desglose de tarifa.
 */
public interface Tarifable {

    /**
     * Calcula el valor final del pasaje por pasajero según la modalidad del viaje.
     *
     * @return tarifa final por pasajero.
     */
    double calcularTarifaPasaje();

    /**
     * Calcula la recaudación total del servicio según los pasajeros vendidos.
     *
     * @return monto total recaudado.
     */
    double calcularRecaudacion();

    /**
     * Genera un resumen legible con el desglose de tarifa y ocupación.
     *
     * @return detalle formateado para mostrar al usuario.
     */
    String generarDetalleTarifa();
}

