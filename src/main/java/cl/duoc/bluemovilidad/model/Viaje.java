package cl.duoc.bluemovilidad.model;

import java.time.LocalDate;

/**
 * Clase base abstracta que representa un viaje programado en el terminal Blue Movilidad.
 * Colabora con {@link Bus} e implementa {@link Tarifable}.
 */
public abstract class Viaje implements Tarifable {

    private int id;
    private Bus bus;
    private String origen;
    private String destino;
    private LocalDate fechaSalida;
    private double precioBase;
    private int pasajerosVendidos;

    protected Viaje(int id, Bus bus, String origen, String destino, LocalDate fechaSalida,
                    double precioBase, int pasajerosVendidos) {
        this.id = id;
        this.bus = bus;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
        this.precioBase = precioBase;
        this.pasajerosVendidos = pasajerosVendidos;
    }

    protected Viaje(Bus bus, String origen, String destino, LocalDate fechaSalida,
                    double precioBase, int pasajerosVendidos) {
        this(0, bus, origen, destino, fechaSalida, precioBase, pasajerosVendidos);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public int getPasajerosVendidos() {
        return pasajerosVendidos;
    }

    public void setPasajerosVendidos(int pasajerosVendidos) {
        this.pasajerosVendidos = pasajerosVendidos;
    }

    /**
     * Propiedad de conveniencia para mostrar la patente del bus en TableView.
     */
    public String getPatenteBus() {
        return bus != null ? bus.getPatente() : "";
    }

    /**
     * Propiedad de conveniencia para mostrar el conductor en TableView.
     */
    public String getNombreConductor() {
        return bus != null ? bus.getNombreConductor() : "";
    }

    /**
     * Propiedad de conveniencia para mostrar la ruta Origen -> Destino.
     */
    public String getRuta() {
        return origen + " -> " + destino;
    }

    public abstract String getTipoViaje();

    public abstract String getDetalleEspecifico();

    @Override
    public double calcularRecaudacion() {
        return calcularTarifaPasaje() * pasajerosVendidos;
    }

    /**
     * Valida los atributos comunes de todo viaje programado.
     *
     * @throws ValidacionException si existe algún dato inválido o inconsistencia de capacidad.
     */
    public void validar() throws ValidacionException {
        if (bus == null || bus.getId() <= 0) {
            throw new ValidacionException("Debe seleccionar un bus registrado.");
        }
        if (origen == null || origen.trim().isEmpty()) {
            throw new ValidacionException("La ciudad de origen es obligatoria.");
        }
        if (destino == null || destino.trim().isEmpty()) {
            throw new ValidacionException("La ciudad de destino es obligatoria.");
        }
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new ValidacionException("El origen y el destino no pueden ser iguales.");
        }
        if (fechaSalida == null) {
            throw new ValidacionException("La fecha de salida es obligatoria.");
        }
        if (precioBase <= 0) {
            throw new ValidacionException("El precio base debe ser mayor a 0.");
        }
        if (pasajerosVendidos < 0) {
            throw new ValidacionException("Los pasajeros vendidos no pueden ser negativos.");
        }
        if (pasajerosVendidos > bus.getCapacidadAsientos()) {
            throw new ValidacionException("Los pasajeros vendidos (" + pasajerosVendidos
                    + ") superan la capacidad del bus (" + bus.getCapacidadAsientos() + " asientos).");
        }
    }

    /**
     * Sobrecarga 1: evalúa si el viaje coincide con un criterio textual.
     */
    public boolean coincideCon(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return true;
        }
        String filtro = criterio.trim().toLowerCase();
        return getRuta().toLowerCase().contains(filtro)
                || getPatenteBus().toLowerCase().contains(filtro)
                || getNombreConductor().toLowerCase().contains(filtro)
                || getDetalleEspecifico().toLowerCase().contains(filtro);
    }

    /**
     * Sobrecarga 2: evalúa si el viaje coincide con un criterio textual y un tipo específico.
     */
    public boolean coincideCon(String criterio, String tipo) {
        boolean coincideTipo = (tipo == null || tipo.equalsIgnoreCase("Todos")
                || getTipoViaje().equalsIgnoreCase(tipo));
        return coincideTipo && coincideCon(criterio);
    }
}

