package cl.duoc.bluemovilidad.model;

/**
 * Representa un bus de la flota de Blue Movilidad y su conductor asignado.
 */
public class Bus {

    private int id;
    private String patente;
    private String modelo;
    private int capacidadAsientos;
    private String nombreConductor;

    public Bus() {
    }

    public Bus(int id, String patente, String modelo, int capacidadAsientos, String nombreConductor) {
        this.id = id;
        this.patente = patente;
        this.modelo = modelo;
        this.capacidadAsientos = capacidadAsientos;
        this.nombreConductor = nombreConductor;
    }

    public Bus(String patente, String modelo, int capacidadAsientos, String nombreConductor) {
        this(0, patente, modelo, capacidadAsientos, nombreConductor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCapacidadAsientos() {
        return capacidadAsientos;
    }

    public void setCapacidadAsientos(int capacidadAsientos) {
        this.capacidadAsientos = capacidadAsientos;
    }

    public String getNombreConductor() {
        return nombreConductor;
    }

    public void setNombreConductor(String nombreConductor) {
        this.nombreConductor = nombreConductor;
    }

    /**
     * Valida la integridad de los atributos del bus.
     *
     * @throws ValidacionException si algún campo es inválido.
     */
    public void validar() throws ValidacionException {
        if (patente == null || patente.trim().length() < 5) {
            throw new ValidacionException("La patente es obligatoria (mínimo 5 caracteres).");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del bus es obligatorio.");
        }
        if (capacidadAsientos <= 0) {
            throw new ValidacionException("La capacidad de asientos debe ser mayor a 0.");
        }
        if (nombreConductor == null || nombreConductor.trim().isEmpty()) {
            throw new ValidacionException("El nombre del conductor es obligatorio.");
        }
    }

    @Override
    public String toString() {
        return patente + " - " + modelo + " (" + capacidadAsientos + " asientos)";
    }
}

