package org.example.dsy1102eft.repository;

import org.example.dsy1102eft.dao.ClienteDAO;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.model.Cliente;

import java.util.List;

public class ClienteRepository {
    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public List<Cliente> listar() throws PersistenciaException { return dao.obtenerTodos(); }
    public void registrar(Cliente cliente) throws PersistenciaException { dao.insertar(cliente); }
    public void actualizar(Cliente cliente) throws PersistenciaException { dao.actualizar(cliente); }
    public void eliminar(String rut) throws PersistenciaException { dao.eliminar(rut); }
}
