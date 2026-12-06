package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.model.Producto;

import java.util.List;

public interface ProductoDAO {
    List<Producto> obtenerTodos() throws PersistenciaException;
    void insertar(Producto producto) throws PersistenciaException;
    void actualizar(Producto producto) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    void ingresarProduccion(String codigo, int cantidad) throws PersistenciaException;

}
