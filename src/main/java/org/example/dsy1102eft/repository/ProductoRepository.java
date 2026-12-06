package org.example.dsy1102eft.repository;

import org.example.dsy1102eft.dao.ProductoDAO;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.model.Producto;

import java.util.List;

public class ProductoRepository {
    private final ProductoDAO productoDAO;

    public ProductoRepository(ProductoDAO productoDAO){
        this.productoDAO = productoDAO;
    }
public List<Producto> listarProductos() throws PersistenciaException
{
        return productoDAO.obtenerTodos();
}
public void registrarProducto(Producto producto) throws PersistenciaException {
        productoDAO.insertar(producto);
}
public void actualizarProducto(Producto producto) throws PersistenciaException{
        productoDAO.actualizar(producto);
}
public void eliminarProducto(String codigo) throws PersistenciaException{
        productoDAO.eliminar(codigo);
}
public void ingresarProduccion(String codigo, int cantidad) throws PersistenciaException {
        productoDAO.ingresarProduccion(codigo, cantidad);
    }
}
