package cl.duoc.bluemovilidad.model;

import java.time.LocalDate;

/**
 * Representa un viaje interurbano de larga distancia con opción de salón cama y refrigerio.
 */
public class ViajeInterurbano extends Viaje {

    public static final double RECARGO_SALON_CAMA = 8000.0;
    public static final double RECARGO_REFRIGERIO = 2500.0;

    private int kilometros;
    private boolean servicioCama;
    private boolean incluyeRefrigerio;

    public ViajeInterurbano(int id, Bus bus, String origen, String destino, LocalDate fechaSalida,
                            double precioBase, int pasajerosVendidos,
                            int kilometros, boolean servicioCama, boolean incluyeRefrigerio) {
        super(id, bus, origen, destino, fechaSalida, precioBase, pasajerosVendidos);
        this.kilometros = kilometros;
        this.servicioCama = servicioCama;
        this.incluyeRefrigerio = incluyeRefrigerio;
    }

    public ViajeInterurbano(Bus bus, String origen, String destino, LocalDate fechaSalida,
                            double precioBase, int pasajerosVendidos,
                            int kilometros, boolean servicioCama, boolean incluyeRefrigerio) {
        this(0, bus, origen, destino, fechaSalida, precioBase, pasajerosVendidos,
                kilometros, servicioCama, incluyeRefrigerio);
    }

    public int getKilometros() {
        return kilometros;
    }

    public void setKilometros(int kilometros) {
        this.kilometros = kilometros;
    }

    public boolean isServicioCama() {
        return servicioCama;
    }

    public void setServicioCama(boolean servicioCama) {
        this.servicioCama = servicioCama;
    }

    public boolean isIncluyeRefrigerio() {
        return incluyeRefrigerio;
    }

    public void setIncluyeRefrigerio(boolean incluyeRefrigerio) {
        this.incluyeRefrigerio = incluyeRefrigerio;
    }

    @Override
    public String getTipoViaje() {
        return "Interurbano";
    }

    @Override
    public String getDetalleEspecifico() {
        return kilometros + " km | " + (servicioCama ? "Salón Cama" : "Semi Cama")
                + (incluyeRefrigerio ? " | Con refrigerio" : "");
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (kilometros <= 0) {
            throw new ValidacionException("La distancia en kilómetros debe ser mayor a 0.");
        }
    }

    @Override
    public double calcularTarifaPasaje() {
        double recargoCama = servicioCama ? RECARGO_SALON_CAMA : 0.0;
        double recargoRefrigerio = incluyeRefrigerio ? RECARGO_REFRIGERIO : 0.0;
        return getPrecioBase() + recargoCama + recargoRefrigerio;
    }

    @Override
    public String generarDetalleTarifa() {
        StringBuilder sb = new StringBuilder();
        sb.append("Servicio Interurbano: ").append(getRuta()).append(" (").append(kilometros).append(" km)\n");
        sb.append("Bus asignado: ").append(getPatenteBus()).append(" (Cond. ").append(getNombreConductor()).append(")\n");
        sb.append("Precio base: $").append(String.format("%,.0f", getPrecioBase())).append("\n");
        if (servicioCama) {
            sb.append("Adicional Salón Cama: $").append(String.format("%,.0f", RECARGO_SALON_CAMA)).append("\n");
        }
        if (incluyeRefrigerio) {
            sb.append("Servicio de refrigerio: $").append(String.format("%,.0f", RECARGO_REFRIGERIO)).append("\n");
        }
        sb.append("Tarifa final por pasaje: $").append(String.format("%,.0f", calcularTarifaPasaje())).append("\n");
        sb.append("Pasajeros vendidos: ").append(getPasajerosVendidos())
                .append(" / ").append(getBus().getCapacidadAsientos()).append("\n");
        sb.append("RECAUDACIÓN DEL SERVICIO: $").append(String.format("%,.0f", calcularRecaudacion()));
        return sb.toString();
    }
}

