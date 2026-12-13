package com.example.cateringdb.controller;

import com.example.cateringdb.dao.ClienteJdbcDAO;
import com.example.cateringdb.dao.PersistenciaException;
import com.example.cateringdb.dao.ServicioJdbcDAO;
import com.example.cateringdb.modelo.ConGarzones;
import com.example.cateringdb.modelo.EstadoServicio;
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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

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

        tblServicios.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(ServicioBanqueteria servicio, boolean vacio) {
                super.updateItem(servicio, vacio);
                getStyleClass().removeAll("estado-cotizado", "estado-confirmado",
                        "estado-preparacion", "estado-realizado");
                if (!vacio && servicio != null) {
                    getStyleClass().add(clasePorEstado(servicio.getEstado()));
                }
            }
        });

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

    private String clasePorEstado(String estado) {
        return switch (estado) {
            case EstadoServicio.CONFIRMADO -> "estado-confirmado";
            case EstadoServicio.EN_PREPARACION -> "estado-preparacion";
            case EstadoServicio.REALIZADO -> "estado-realizado";
            default -> "estado-cotizado";
        };
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        filtrados.setPredicate(servicio -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || servicio.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || servicio.getCodigo().toLowerCase().contains(texto)
                    || servicio.getCliente().getRut().toLowerCase().contains(texto)
                    || servicio.getCliente().getNombreParaMostrar().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void actualizarIndicadores() {
        lblCantidad.setText(String.valueOf(repoServicios.getServicios().size()));
        lblTotal.setText(formatearPesos(repoServicios.calcularTotal()));
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ServicioBanqueteria seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un servicio de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        ServicioBanqueteria seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un servicio de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas eliminar el servicio " + seleccionado.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText("Eliminar servicio");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repoServicios.eliminar(seleccionado);
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void onAvanzarEstado() {
        ServicioBanqueteria seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Selecciona un servicio de la tabla para avanzar su estado.");
            return;
        }
        try {
            repoServicios.avanzarEstado(seleccionado);
        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(ServicioBanqueteria servicioAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    PrincipalController.class.getResource("/com/example/cateringdb/formulario-servicio.fxml"));
            Scene escena = new Scene(loader.load());
            FormularioServicioController formulario = loader.getController();
            formulario.inicializar(repoServicios, repoClientes, servicioAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(servicioAEditar == null ? "Registrar servicio" : "Editar servicio");
            ventana.setScene(escena);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();
            tblServicios.refresh();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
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
