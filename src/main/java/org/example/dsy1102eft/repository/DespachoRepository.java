package org.example.dsy1102eft.repository;

import org.example.dsy1102eft.dao.DespachoDAO;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.model.Despacho;
import java.time.LocalDate;
import java.util.List;

public class DespachoRepository {
    private final DespachoDAO dao;

    public DespachoRepository(DespachoDAO dao) {
        this.dao = dao;
    }

    public List<Despacho> listar() throws PersistenciaException { return dao.listar(); }
    public void crear(String numero, LocalDate fecha, String rut) throws PersistenciaException {
        dao.crear(numero, fecha, rut);
    }
    public void agregarDetalle(String numero, String codigo, int cantidad) throws PersistenciaException {
        dao.agregarDetalle(numero, codigo, cantidad);
    }
    public void quitarDetalle(String numero, String codigo) throws PersistenciaException {
        dao.quitarDetalle(numero, codigo);
    }
    public void confirmar(String numero) throws PersistenciaException, StockInsuficienteException { dao.confirmar(numero); }
    public void cancelar(String numero) throws PersistenciaException { dao.cancelar(numero); }
}