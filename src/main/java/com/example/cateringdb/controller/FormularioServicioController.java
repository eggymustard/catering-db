package com.example.cateringdb.controller;

import com.example.cateringdb.dao.PersistenciaException;
import com.example.cateringdb.modelo.Buffet;
import com.example.cateringdb.modelo.Cliente;
import com.example.cateringdb.modelo.ClienteEmpresa;
import com.example.cateringdb.modelo.ClientePersona;
import com.example.cateringdb.modelo.Coctel;
import com.example.cateringdb.modelo.Comuna;
import com.example.cateringdb.modelo.MenuServido;
import com.example.cateringdb.modelo.ServicioBanqueteria;
import com.example.cateringdb.modelo.TipoBocado;
import com.example.cateringdb.modelo.TipoMenu;
import com.example.cateringdb.modelo.TipoServicio;
import com.example.cateringdb.repository.ClienteRepository;
import com.example.cateringdb.repository.ServicioRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioServicioController {

    private static final String PERSONA = "Persona";
    private static final String EMPRESA = "Empresa";

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private ComboBox<String> cmbTipoCliente;
    @FXML private TextField txtRut;
    @FXML private Label lblDato1;
    @FXML private TextField txtDato1;
    @FXML private Label lblDato2;
    @FXML private TextField txtDato2;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFechaEvento;
    @FXML private TextField txtInvitados;
    @FXML private ComboBox<String> cmbComuna;
    @FXML private Label lblEstado;

    @FXML private GridPane panelCoctel;
    @FXML private TextField txtBocados;
    @FXML private ComboBox<String> cmbTipoBocado;

    @FXML private GridPane panelBuffet;
    @FXML private TextField txtEstaciones;
    @FXML private CheckBox chkPostres;

    @FXML private GridPane panelMenu;
    @FXML private TextField txtTiempos;
    @FXML private ComboBox<String> cmbTipoMenu;

    private ServicioRepository repoServicios;
    private ClienteRepository repoClientes;
    private ServicioBanqueteria servicioAEditar;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TipoServicio.TODOS);
        cmbComuna.getItems().addAll(Comuna.TODAS);
        cmbTipoBocado.getItems().addAll(TipoBocado.TODOS);
        cmbTipoMenu.getItems().addAll(TipoMenu.TODOS);
        cmbTipoCliente.getItems().addAll(PERSONA, EMPRESA);
        cmbTipoCliente.setValue(PERSONA);

        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> habilitarDatosDelTipo(tipo));
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> habilitarClienteNuevo(nuevo));
        cmbTipoCliente.valueProperty().addListener((obs, anterior, tipo) -> actualizarEtiquetasCliente(tipo));

        habilitarClienteNuevo(false);
        actualizarEtiquetasCliente(PERSONA);
    }

    public void inicializar(ServicioRepository repoServicios, ClienteRepository repoClientes,
                            ServicioBanqueteria servicioAEditar) {
        this.repoServicios = repoServicios;
        this.repoClientes = repoClientes;
        this.servicioAEditar = servicioAEditar;
        cmbCliente.setItems(repoClientes.getClientes());
        if (servicioAEditar != null) {
            cargarDatos(servicioAEditar);
        }
    }

    private void cargarDatos(ServicioBanqueteria s) {
        lblTituloFormulario.setText("Editar servicio " + s.getCodigo());
        cmbCliente.setValue(s.getCliente());
        cmbTipo.setValue(s.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(s.getCodigo());
        txtCodigo.setDisable(true);
        dpFechaEvento.setValue(s.getFechaEvento());
        txtInvitados.setText(String.valueOf(s.getCantidadInvitados()));
        cmbComuna.setValue(s.getComuna());
        lblEstado.setText(s.getEstado());

        if (s instanceof Coctel coctel) {
            txtBocados.setText(String.valueOf(coctel.getBocadosPorPersona()));
            cmbTipoBocado.setValue(coctel.getTipoBocado());
        } else if (s instanceof Buffet buffet) {
            txtEstaciones.setText(String.valueOf(buffet.getCantidadEstaciones()));
            chkPostres.setSelected(buffet.isIncluyePostres());
        } else if (s instanceof MenuServido menu) {
            txtTiempos.setText(String.valueOf(menu.getCantidadTiempos()));
            cmbTipoMenu.setValue(menu.getTipoMenu());
        }
    }

    private void habilitarDatosDelTipo(String tipo) {
        panelCoctel.setDisable(!TipoServicio.COCTEL.equals(tipo));
        panelBuffet.setDisable(!TipoServicio.BUFFET.equals(tipo));
        panelMenu.setDisable(!TipoServicio.MENU_SERVIDO.equals(tipo));
    }

    private void habilitarClienteNuevo(boolean nuevo) {
        cmbCliente.setDisable(nuevo);
        cmbTipoCliente.setDisable(!nuevo);
        txtRut.setDisable(!nuevo);
        txtDato1.setDisable(!nuevo);
        txtDato2.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
    }

    private void actualizarEtiquetasCliente(String tipoCliente) {
        if (EMPRESA.equals(tipoCliente)) {
            lblDato1.setText("Razón social:");
            lblDato2.setText("Contacto:");
        } else {
            lblDato1.setText("Nombre:");
            lblDato2.setText("Apellido:");
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            ServicioBanqueteria servicio = construirServicio(cliente);
            if (chkClienteNuevo.isSelected()) {
                repoClientes.agregar(cliente);
            }
            if (servicioAEditar == null) {
                repoServicios.agregar(servicio);
            } else {
                repoServicios.actualizar(servicio);
            }
            cerrar();
        } catch (IllegalArgumentException e) {
            mostrarError("Revisa los datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    private Cliente obtenerCliente() {
        if (!chkClienteNuevo.isSelected()) {
            if (cmbCliente.getValue() == null) {
                throw new IllegalArgumentException("Selecciona un cliente registrado o marca \"Registrar un cliente nuevo\".");
            }
            return cmbCliente.getValue();
        }
        if (EMPRESA.equals(cmbTipoCliente.getValue())) {
            return new ClienteEmpresa(txtRut.getText(), txtTelefono.getText(), txtCorreo.getText(),
                    txtDato1.getText(), txtDato2.getText());
        }
        return new ClientePersona(txtRut.getText(), txtTelefono.getText(), txtCorreo.getText(),
                txtDato1.getText(), txtDato2.getText());
    }

    private ServicioBanqueteria construirServicio(Cliente cliente) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de servicio.");
        }
        String codigo = txtCodigo.getText();
        LocalDate fecha = dpFechaEvento.getValue();
        int invitados = leerEntero(txtInvitados, "Invitados");
        String comuna = cmbComuna.getValue();

        if (servicioAEditar == null) {
            if (TipoServicio.COCTEL.equals(tipo)) {
                return new Coctel(codigo, fecha, invitados, comuna, cliente,
                        leerEntero(txtBocados, "Bocados por persona"), cmbTipoBocado.getValue());
            } else if (TipoServicio.BUFFET.equals(tipo)) {
                return new Buffet(codigo, fecha, invitados, comuna, cliente,
                        leerEntero(txtEstaciones, "Estaciones"), chkPostres.isSelected());
            }
            return new MenuServido(codigo, fecha, invitados, comuna, cliente,
                    leerEntero(txtTiempos, "Cantidad de tiempos"), cmbTipoMenu.getValue());
        }

        if (fecha != null && !fecha.equals(servicioAEditar.getFechaEvento()) && fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La nueva fecha del evento no puede ser anterior a hoy.");
        }

        String estado = servicioAEditar.getEstado();
        if (TipoServicio.COCTEL.equals(tipo)) {
            return new Coctel(codigo, fecha, invitados, comuna, cliente, estado,
                    leerEntero(txtBocados, "Bocados por persona"), cmbTipoBocado.getValue());
        } else if (TipoServicio.BUFFET.equals(tipo)) {
            return new Buffet(codigo, fecha, invitados, comuna, cliente, estado,
                    leerEntero(txtEstaciones, "Estaciones"), chkPostres.isSelected());
        }
        return new MenuServido(codigo, fecha, invitados, comuna, cliente, estado,
                leerEntero(txtTiempos, "Cantidad de tiempos"), cmbTipoMenu.getValue());
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(titulo);
        alerta.showAndWait();
    }
}
