package com.example.cateringdb.controller;

import com.example.cateringdb.dao.ClienteJdbcDAO;
import com.example.cateringdb.dao.PersistenciaException;
import com.example.cateringdb.dao.ServicioJdbcDAO;
import com.example.cateringdb.modelo.ConGarzones;
import com.example.cateringdb.modelo.ServicioBanqueteria;
import com.example.cateringdb.modelo.TipoServicio;
import com.example.cateringdb.repository.ClienteRepository;
import com.example.cateringdb.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class PrincipalController {

    private static final String TODOS = "Todos";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<ServicioBanqueteria> tblServicios;
    @FXML private TableColumn<ServicioBanqueteria, String> colCodigo;
    @FXML private TableColumn<ServicioBanqueteria, String> colTipo;
    @FXML private TableColumn<ServicioBanqueteria, String> colCliente;
    @FXML private TableColumn<ServicioBanqueteria, String> colRut;
    @FXML private TableColumn<ServicioBanqueteria, String> colFecha;
    @FXML private TableColumn<ServicioBanqueteria, String> colInvitados;
    @FXML private TableColumn<ServicioBanqueteria, String> colEstado;
    @FXML private TableColumn<ServicioBanqueteria, String> colGarzones;
    @FXML private TableColumn<ServicioBanqueteria, String> colCosto;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    private final ClienteRepository repoClientes = new ClienteRepository(new ClienteJdbcDAO());
    private final ServicioRepository repoServicios = new ServicioRepository(new ServicioJdbcDAO());

    private FilteredList<ServicioBanqueteria> filtrados;

    @FXML
    private void initialize() {
        configurarColumnas();
        filtrados = new FilteredList<>(repoServicios.getServicios(), s -> true);
        tblServicios.setItems(filtrados);

        cmbFiltroTipo.getItems().add(TODOS);
        cmbFiltroTipo.getItems().addAll(TipoServicio.TODOS);
        cmbFiltroTipo.setValue(TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        repoServicios.getServicios().addListener(
                (ListChangeListener<ServicioBanqueteria>) cambio -> actualizarIndicadores());

        try {
            repoClientes.cargar();
            repoServicios.cargar(repoClientes.getClientes());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo conectar con la base de datos. Revisa que MySQL esté encendido.\n"
                    + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombreParaMostrar()));
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getRut()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaEvento().format(FORMATO_FECHA)));
        colInvitados.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCantidadInvitados())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colGarzones.setCellValueFactory(d -> {
            if (d.getValue() instanceof ConGarzones conGarzones) {
                return new SimpleStringProperty(String.valueOf(conGarzones.calcularGarzones()));
            }
            return new SimpleStringProperty("—");
        });
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(formatearPesos(d.getValue().calcularCosto())));
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        filtrados.setPredicate(servicio -> {
            if (tipo != null && !TODOS.equals(tipo) && !servicio.getTipo().equals(tipo)) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return servicio.getCodigo().toLowerCase().contains(texto)
                    || servicio.getCliente().getRut().toLowerCase().contains(texto)
                    || servicio.getCliente().getNombreParaMostrar().toLowerCase().contains(texto);
        });
    }

    private void actualizarIndicadores() {
        lblCantidad.setText(String.valueOf(repoServicios.getServicios().size()));
        lblTotal.setText(formatearPesos(repoServicios.calcularTotal()));
    }

    @FXML
    private void onNuevo() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                PrincipalController.class.getResource("/com/example/cateringdb/formulario-servicio.fxml"));
        Scene escena = new Scene(loader.load());
        FormularioServicioController controlador = loader.getController();
        controlador.inicializar(repoServicios, repoClientes, null);
        Stage ventana = new Stage();
        ventana.setTitle("Registrar servicio");
        ventana.setScene(escena);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();
    }

    @FXML
    private void onEditar() throws IOException {
        ServicioBanqueteria seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un servicio de la tabla para editarlo.");
            return;
        }
        FXMLLoader loader = new FXMLLoader(
                PrincipalController.class.getResource("/com/example/cateringdb/formulario-servicio.fxml"));
        Scene escena = new Scene(loader.load());
        FormularioServicioController controlador = loader.getController();
        controlador.inicializar(repoServicios, repoClientes, seleccionado);
        Stage ventana = new Stage();
        ventana.setTitle("Editar servicio");
        ventana.setScene(escena);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();
    }

    static String formatearPesos(int monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }

    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText("Error");
        alerta.showAndWait();
    }
}
