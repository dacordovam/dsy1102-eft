package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.model.Despacho;

import java.time.LocalDate;
import java.util.List;

public interface DespachoDAO {
    List<Despacho> listar() throws PersistenciaException;
    void crear(String numero, LocalDate fecha, String rut) throws PersistenciaException;
    void agregarDetalle(String numero, String codigo, int cantidad) throws PersistenciaException;
    void quitarDetalle(String numero, String codigo) throws PersistenciaException;
    void confirmar(String numero) throws PersistenciaException, StockInsuficienteException;
    void cancelar(String numero) throws PersistenciaException;
}
