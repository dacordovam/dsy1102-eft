package org.example.dsy1102eft.service;

import org.example.dsy1102eft.exception.DespachoInvalidoException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.model.DetalleDespacho;
import org.example.dsy1102eft.model.Producto;

import java.util.List;

public class DespachoService {
    public void validarDisponibilidad(List<DetalleDespacho> detalles) throws StockInsuficienteException {
        if (detalles.isEmpty()) {
            throw new DespachoInvalidoException("El despacho debe contener al menos un producto.");
        }
        for (DetalleDespacho detalle : detalles) {
            Producto producto = detalle.getProducto();
            if (detalle.validarCantidad() > producto.getStock()) {
                throw new StockInsuficienteException("Stock insuficiente para " + producto.getCodigo() + ".");
            }
        }
    }
}
