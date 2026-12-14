package cl.duoc.bluemovilidad.controller;

import cl.duoc.bluemovilidad.dao.PersistenciaException;
import cl.duoc.bluemovilidad.model.Bus;
import cl.duoc.bluemovilidad.model.ValidacionException;
import cl.duoc.bluemovilidad.repository.BlueMovilidadRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria de gestión de flota de buses.
 */
public class BusController {

    @FXML private TextField txtPatente;
    @FXML private TextField txtModelo;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtConductor;
    @FXML private Label lblError;
    @FXML private Button btnUsarSeleccionado;

    @FXML private TableView<Bus> tblBuses;
    @FXML private TableColumn<Bus, Integer> colId;
    @FXML private TableColumn<Bus, String> colPatente;
    @FXML private TableColumn<Bus, String> colModelo;
    @FXML private TableColumn<Bus, Integer> colCapacidad;
    @FXML private TableColumn<Bus, String> colConductor;

    private BlueMovilidadRepository repository;
    private Bus busEnEdicion;
    private Bus busSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidadAsientos"));
        colConductor.setCellValueFactory(new PropertyValueFactory<>("nombreConductor"));

        tblBuses.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarBusEnFormulario(newVal);
            }
        });
    }

    public void inicializar(BlueMovilidadRepository repository, boolean modoSeleccion) {
        this.repository = repository;
        tblBuses.setItems(repository.getBusesObservable());
        btnUsarSeleccionado.setVisible(modoSeleccion);
        btnUsarSeleccionado.setManaged(modoSeleccion);
    }

    public Bus getBusSeleccionado() {
        return busSeleccionado;
    }

    private void cargarBusEnFormulario(Bus bus) {
        this.busEnEdicion = bus;
        txtPatente.setText(bus.getPatente());
        txtModelo.setText(bus.getModelo());
        txtCapacidad.setText(String.valueOf(bus.getCapacidadAsientos()));
        txtConductor.setText(bus.getNombreConductor());
    }

    @FXML
    private void handleGuardar() {
        lblError.setText("");
        try {
            String capTexto = txtCapacidad.getText();
            if (capTexto == null || capTexto.trim().isEmpty()) {
                throw new ValidacionException("La capacidad de asientos es obligatoria.");
            }
            int capacidad = Integer.parseInt(capTexto.trim());
            Bus bus = busEnEdicion != null
                    ? new Bus(busEnEdicion.getId(), txtPatente.getText(), txtModelo.getText(),
                    capacidad, txtConductor.getText())
                    : new Bus(txtPatente.getText(), txtModelo.getText(),
                    capacidad, txtConductor.getText());

            repository.guardarBus(bus);
            limpiarFormulario();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            lblError.setText("La capacidad debe ser un número entero válido.");
        } catch (PersistenciaException ex) {
            lblError.setText("Error BD: " + ex.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        lblError.setText("");
        Bus seleccionado = tblBuses.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Seleccione un bus de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarBus(seleccionado);
            limpiarFormulario();
        } catch (PersistenciaException ex) {
            lblError.setText(ex.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void handleUsarSeleccionado() {
        Bus seleccionado = tblBuses.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblError.setText("Seleccione un bus de la tabla.");
            return;
        }
        this.busSeleccionado = seleccionado;
        cerrar();
    }

    @FXML
    private void handleCerrar() {
        cerrar();
    }

    private void limpiarFormulario() {
        busEnEdicion = null;
        txtPatente.clear();
        txtModelo.clear();
        txtCapacidad.clear();
        txtConductor.clear();
        tblBuses.getSelectionModel().clearSelection();
    }

    private void cerrar() {
        Stage stage = (Stage) tblBuses.getScene().getWindow();
        stage.close();
    }
}

