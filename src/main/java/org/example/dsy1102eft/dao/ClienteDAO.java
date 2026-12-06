package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.model.Cliente;

import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}
