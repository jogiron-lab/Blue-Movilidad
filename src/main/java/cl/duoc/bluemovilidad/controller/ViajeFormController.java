package cl.duoc.bluemovilidad.controller;

import cl.duoc.bluemovilidad.dao.PersistenciaException;
import cl.duoc.bluemovilidad.model.Bus;
import cl.duoc.bluemovilidad.model.ValidacionException;
import cl.duoc.bluemovilidad.model.Viaje;
import cl.duoc.bluemovilidad.model.ViajeInterurbano;
import cl.duoc.bluemovilidad.model.ViajeRegional;
import cl.duoc.bluemovilidad.repository.BlueMovilidadRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Controlador de la vista secundaria para programar o editar un {@link Viaje}.
 */
public class ViajeFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Bus> cmbBus;
    @FXML private Button btnNuevoBus;
    @FXML private TextField txtOrigen;
    @FXML private TextField txtDestino;
    @FXML private DatePicker dpFechaSalida;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtPasajeros;

    @FXML private VBox panelRegional;
    @FXML private TextField txtParadas;
    @FXML private CheckBox chkEquipajeExtra;

    @FXML private VBox panelInterurbano;
    @FXML private TextField txtKilometros;
    @FXML private CheckBox chkServicioCama;
    @FXML private CheckBox chkIncluyeRefrigerio;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private BlueMovilidadRepository repository;
    private Viaje viajeEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll("Regional", "Interurbano");
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelPorTipo(newVal));
        cmbTipo.getSelectionModel().selectFirst();
        dpFechaSalida.setValue(LocalDate.now());
    }

    public void inicializar(BlueMovilidadRepository repository, Viaje viajeEnEdicion) {
        this.repository = repository;
        this.viajeEnEdicion = viajeEnEdicion;

        cmbBus.setItems(repository.getBusesObservable());

        if (viajeEnEdicion != null) {
            cargarDatosEdicion(viajeEnEdicion);
        } else if (!cmbBus.getItems().isEmpty()) {
            cmbBus.getSelectionModel().selectFirst();
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarDatosEdicion(Viaje viaje) {
        lblTitulo.setText("Editar Viaje #" + viaje.getId());
        cmbTipo.setValue(viaje.getTipoViaje());
        cmbTipo.setDisable(true);
        txtOrigen.setText(viaje.getOrigen());
        txtDestino.setText(viaje.getDestino());
        dpFechaSalida.setValue(viaje.getFechaSalida());
        txtPrecioBase.setText(String.valueOf((long) viaje.getPrecioBase()));
        txtPasajeros.setText(String.valueOf(viaje.getPasajerosVendidos()));

        for (Bus b : cmbBus.getItems()) {
            if (b.getId() == viaje.getBus().getId()) {
                cmbBus.setValue(b);
                break;
            }
        }

        if (viaje instanceof ViajeRegional regional) {
            txtParadas.setText(String.valueOf(regional.getParadasIntermedias()));
            chkEquipajeExtra.setSelected(regional.isEquipajeExtra());
        } else if (viaje instanceof ViajeInterurbano interurbano) {
            txtKilometros.setText(String.valueOf(interurbano.getKilometros()));
            chkServicioCama.setSelected(interurbano.isServicioCama());
            chkIncluyeRefrigerio.setSelected(interurbano.isIncluyeRefrigerio());
        }
    }

    private void actualizarPanelPorTipo(String tipo) {
        boolean esRegional = "Regional".equals(tipo);
        panelRegional.setVisible(esRegional);
        panelRegional.setManaged(esRegional);
        panelInterurbano.setVisible(!esRegional);
        panelInterurbano.setManaged(!esRegional);
    }

    @FXML
    private void handleAbrirBuses() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bluemovilidad/view/bus-view.fxml"));
            Parent root = loader.load();

            BusController controller = loader.getController();
            controller.inicializar(repository, true);

            Stage stage = new Stage();
            stage.setTitle("Blue Movilidad - Seleccionar o Registrar Bus");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnNuevoBus.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Bus seleccionado = controller.getBusSeleccionado();
            if (seleccionado != null) {
                cmbBus.setValue(seleccionado);
            }
        } catch (IOException ex) {
            lblError.setText("Error al abrir gestión de buses: " + ex.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        lblError.setText("");
        try {
            Viaje viaje = construirViajeDesdeFormulario();
            repository.guardarViaje(viaje);
            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            lblError.setText("Formato numérico inválido en precio, pasajeros, paradas o kilómetros.");
        } catch (PersistenciaException ex) {
            lblError.setText("Error al guardar en base de datos: " + ex.getMessage());
        }
    }

    private Viaje construirViajeDesdeFormulario() throws ValidacionException {
        Bus bus = cmbBus.getValue();
        if (bus == null) {
            throw new ValidacionException("Debe seleccionar un bus.");
        }
        String origen = txtOrigen.getText();
        String destino = txtDestino.getText();
        LocalDate fechaSalida = dpFechaSalida.getValue();

        String precioTexto = txtPrecioBase.getText();
        if (precioTexto == null || precioTexto.trim().isEmpty()) {
            throw new ValidacionException("El precio base es obligatorio.");
        }
        double precioBase = Double.parseDouble(precioTexto.trim());

        String pasajerosTexto = txtPasajeros.getText();
        if (pasajerosTexto == null || pasajerosTexto.trim().isEmpty()) {
            throw new ValidacionException("La cantidad de pasajeros vendidos es obligatoria (use 0 si aún no hay ventas).");
        }
        int pasajeros = Integer.parseInt(pasajerosTexto.trim());
        int id = viajeEnEdicion != null ? viajeEnEdicion.getId() : 0;

        if ("Regional".equals(cmbTipo.getValue())) {
            String paradasTexto = txtParadas.getText();
            if (paradasTexto == null || paradasTexto.trim().isEmpty()) {
                throw new ValidacionException("Las paradas intermedias son obligatorias (use 0 si es directo).");
            }
            int paradas = Integer.parseInt(paradasTexto.trim());
            return new ViajeRegional(
                    id, bus, origen, destino, fechaSalida, precioBase, pasajeros,
                    paradas, chkEquipajeExtra.isSelected()
            );
        }

        String kmTexto = txtKilometros.getText();
        if (kmTexto == null || kmTexto.trim().isEmpty()) {
            throw new ValidacionException("La distancia en kilómetros es obligatoria.");
        }
        int km = Integer.parseInt(kmTexto.trim());
        return new ViajeInterurbano(
                id, bus, origen, destino, fechaSalida, precioBase, pasajeros,
                km, chkServicioCama.isSelected(), chkIncluyeRefrigerio.isSelected()
        );
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }
}

