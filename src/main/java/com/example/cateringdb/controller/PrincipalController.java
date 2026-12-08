package com.example.cateringdb.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la pantalla principal (principal.fxml).
 * Por ahora solo conecta la vista y abre el formulario con el botón "+ Nuevo servicio".
 */
public class PrincipalController {

    @FXML
    private void onNuevo() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                PrincipalController.class.getResource("/com/example/cateringdb/formulario-servicio.fxml"));
        Stage ventana = new Stage();
        ventana.setTitle("Registrar servicio");
        ventana.setScene(new Scene(loader.load()));
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();
    }
}
