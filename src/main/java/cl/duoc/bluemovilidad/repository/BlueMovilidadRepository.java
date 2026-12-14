package cl.duoc.bluemovilidad.repository;

import cl.duoc.bluemovilidad.dao.BusDAO;
import cl.duoc.bluemovilidad.dao.PersistenciaException;
import cl.duoc.bluemovilidad.dao.ViajeDAO;
import cl.duoc.bluemovilidad.model.Bus;
import cl.duoc.bluemovilidad.model.ValidacionException;
import cl.duoc.bluemovilidad.model.Viaje;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio central de Blue Movilidad.
 * Opera exclusivamente contra las interfaces {@link ViajeDAO} y {@link BusDAO}
 * y centraliza las colecciones observables de la aplicación.
 */
public class BlueMovilidadRepository {

    private final ViajeDAO viajeDAO;
    private final BusDAO busDAO;
    private final ObservableList<Viaje> viajes;
    private final ObservableList<Bus> buses;

    public BlueMovilidadRepository(ViajeDAO viajeDAO, BusDAO busDAO) {
        this.viajeDAO = viajeDAO;
        this.busDAO = busDAO;
        this.viajes = FXCollections.observableArrayList();
        this.buses = FXCollections.observableArrayList();
    }

    public ObservableList<Viaje> getViajesObservable() {
        return viajes;
    }

    public ObservableList<Bus> getBusesObservable() {
        return buses;
    }

    public void recargarDatos() throws PersistenciaException {
        buses.setAll(busDAO.listarTodos());
        viajes.setAll(viajeDAO.listarTodos());
    }

    public void guardarViaje(Viaje viaje) throws ValidacionException, PersistenciaException {
        viaje.validar();
        if (viaje.getId() == 0) {
            viajeDAO.insertar(viaje);
            viajes.add(0, viaje);
        } else {
            viajeDAO.actualizar(viaje);
            recargarDatos();
        }
    }

    public void eliminarViaje(Viaje viaje) throws PersistenciaException {
        if (viaje == null) {
            return;
        }
        viajeDAO.eliminar(viaje.getId());
        viajes.remove(viaje);
    }

    public void guardarBus(Bus bus) throws ValidacionException, PersistenciaException {
        bus.validar();
        if (bus.getId() == 0) {
            busDAO.insertar(bus);
            buses.add(bus);
        } else {
            busDAO.actualizar(bus);
            recargarDatos();
        }
    }

    public void eliminarBus(Bus bus) throws PersistenciaException {
        if (bus == null) {
            return;
        }
        busDAO.eliminar(bus.getId());
        buses.remove(bus);
    }

    /**
     * Calcula la recaudación total recorriendo la colección polimórfica de viajes.
     */
    public double calcularRecaudacionTotal() {
        double total = 0.0;
        for (Viaje viaje : viajes) {
            total += viaje.calcularRecaudacion();
        }
        return total;
    }

    /**
     * Sobrecarga 1: filtra viajes por criterio textual.
     */
    public List<Viaje> buscarViajes(String criterio) {
        List<Viaje> resultado = new ArrayList<>();
        for (Viaje viaje : viajes) {
            if (viaje.coincideCon(criterio)) {
                resultado.add(viaje);
            }
        }
        return resultado;
    }

    /**
     * Sobrecarga 2: filtra viajes por criterio textual y modalidad.
     */
    public List<Viaje> buscarViajes(String criterio, String tipo) {
        List<Viaje> resultado = new ArrayList<>();
        for (Viaje viaje : viajes) {
            if (viaje.coincideCon(criterio, tipo)) {
                resultado.add(viaje);
            }
        }
        return resultado;
    }
}

