package org.example.dsy1102eft.model;

import org.example.dsy1102eft.exception.StockInsuficienteException;

import java.util.List;

public interface GestionInventario {
    void agregarStock(String codigo, int cantidad);
    void descontarStock(String codigo, int cantidad)
        throws StockInsuficienteException;
    int consultarStock(String codigo);
    List<Producto> listarProductos();
}
