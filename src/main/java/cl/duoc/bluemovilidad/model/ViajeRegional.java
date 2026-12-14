package cl.duoc.bluemovilidad.model;

import java.time.LocalDate;

/**
 * Representa un viaje regional de corta o media distancia con paradas intermedias.
 */
public class ViajeRegional extends Viaje {

    public static final double RECARGO_EQUIPAJE_EXTRA = 2500.0;

    private int paradasIntermedias;
    private boolean equipajeExtra;

    public ViajeRegional(int id, Bus bus, String origen, String destino, LocalDate fechaSalida,
                         double precioBase, int pasajerosVendidos,
                         int paradasIntermedias, boolean equipajeExtra) {
        super(id, bus, origen, destino, fechaSalida, precioBase, pasajerosVendidos);
        this.paradasIntermedias = paradasIntermedias;
        this.equipajeExtra = equipajeExtra;
    }

    public ViajeRegional(Bus bus, String origen, String destino, LocalDate fechaSalida,
                         double precioBase, int pasajerosVendidos,
                         int paradasIntermedias, boolean equipajeExtra) {
        this(0, bus, origen, destino, fechaSalida, precioBase, pasajerosVendidos,
                paradasIntermedias, equipajeExtra);
    }

    public int getParadasIntermedias() {
        return paradasIntermedias;
    }

    public void setParadasIntermedias(int paradasIntermedias) {
        this.paradasIntermedias = paradasIntermedias;
    }

    public boolean isEquipajeExtra() {
        return equipajeExtra;
    }

    public void setEquipajeExtra(boolean equipajeExtra) {
        this.equipajeExtra = equipajeExtra;
    }

    @Override
    public String getTipoViaje() {
        return "Regional";
    }

    @Override
    public String getDetalleEspecifico() {
        return paradasIntermedias + " parada(s)"
                + (equipajeExtra ? " | Equipaje extra" : " | Equipaje estándar");
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (paradasIntermedias < 0) {
            throw new ValidacionException("Las paradas intermedias no pueden ser negativas.");
        }
    }

    @Override
    public double calcularTarifaPasaje() {
        return getPrecioBase() + (equipajeExtra ? RECARGO_EQUIPAJE_EXTRA : 0.0);
    }

    @Override
    public String generarDetalleTarifa() {
        StringBuilder sb = new StringBuilder();
        sb.append("Servicio Regional: ").append(getRuta()).append("\n");
        sb.append("Bus asignado: ").append(getPatenteBus()).append(" (Cond. ").append(getNombreConductor()).append(")\n");
        sb.append("Precio base: $").append(String.format("%,.0f", getPrecioBase())).append("\n");
        if (equipajeExtra) {
            sb.append("Recargo equipaje extra: $").append(String.format("%,.0f", RECARGO_EQUIPAJE_EXTRA)).append("\n");
        }
        sb.append("Tarifa final por pasaje: $").append(String.format("%,.0f", calcularTarifaPasaje())).append("\n");
        sb.append("Pasajeros vendidos: ").append(getPasajerosVendidos())
                .append(" / ").append(getBus().getCapacidadAsientos()).append("\n");
        sb.append("RECAUDACIÓN DEL SERVICIO: $").append(String.format("%,.0f", calcularRecaudacion()));
        return sb.toString();
    }
}

