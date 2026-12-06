package org.example.dsy1102eft.model;

import org.example.dsy1102eft.exception.ProductoDuplicadoException;
import org.example.dsy1102eft.exception.ProductoNoEncontradoException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import java.util.ArrayList;
import java.util.List;

public class Inventario implements GestionInventario{
    private List<Producto> productos = new ArrayList<>();

    @Override
    public void agregarStock(String codigo, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        for (Producto producto : productos) {
            if(producto.getCodigo().equals(codigo)){
                producto.agregarStock(cantidad);
                return;
            }
        }
        throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
    }

    @Override
    public void descontarStock(String codigo, int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(codigo)){
                producto.descontarStock(cantidad);
                return;
            }
        }
        throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
    }

    @Override
    public int consultarStock(String codigo) {
        for (Producto producto : productos) {
            if (producto.getCodigo().equals(codigo)){
                return producto.getStock();
            }
        }
        throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
    }

    @Override
    public List<Producto> listarProductos() {
        return new ArrayList<>(productos);
    }
    public void registrarProducto(Producto producto) {
        for (Producto existente : productos) {
            if (existente.getCodigo().equals(producto.getCodigo())){
                throw new ProductoDuplicadoException("Ya existe un producto con el codigo: " + producto.getCodigo());
            }
        }
        productos.add(producto);
    }
}
