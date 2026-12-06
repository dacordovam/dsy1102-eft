package org.example.dsy1102eft.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.example.dsy1102eft.model.Despacho;
import org.example.dsy1102eft.model.DetalleDespacho;

public class DetalleDespachoController {
    @FXML private Label resumen;
    @FXML private TableView<DetalleDespacho> detalles;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoCodigo;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoProducto;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoCantidad;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoPrecioUnitario;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoSubtotal;

    @FXML
    private void initialize() {
        colDetalleDespachoCodigo.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getProducto().getCodigo()));
        colDetalleDespachoProducto.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getProducto().getNombre()));
        colDetalleDespachoCantidad.setCellValueFactory(celda ->
                new SimpleStringProperty(String.valueOf(celda.getValue().getCantidad())));
        colDetalleDespachoPrecioUnitario.setCellValueFactory(celda ->
                new SimpleStringProperty("$ " + celda.getValue().getPrecioUnitario()));
        colDetalleDespachoSubtotal.setCellValueFactory(celda ->
                new SimpleStringProperty("$ " + celda.getValue().calcularSubtotal()));
    }

    public void mostrarDespacho(Despacho despacho) {
        resumen.setText("Cliente: " + despacho.getCliente().getNombre()
                + " | Estado: " + despacho.getEstado() + " | Total: $ " + despacho.calcularTotal());
        detalles.getItems().setAll(despacho.getDetalles());
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) resumen.getScene().getWindow();
        ventana.close();
    }
}
