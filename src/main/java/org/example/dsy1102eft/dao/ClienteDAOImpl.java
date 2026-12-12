package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.conexion.ConexionBD;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {
    private static int minimo;

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement("SELECT rut,nombre,direccion,telefono FROM cliente ORDER BY rut");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                clientes.add(new Cliente(filas.getString(1), filas.getString(2), filas.getString(3), filas.getString(4)));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron consultar los clientes.", e);
        }
    }

    public void insertar(Cliente cliente) throws PersistenciaException {
        escribir("INSERT INTO cliente (nombre,direccion,telefono,rut) VALUES (?,?,?,?)", cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        escribir("UPDATE cliente SET nombre=?,direccion=?,telefono=? WHERE rut=?", cliente);
    }

    private void escribir(String sql, Cliente cliente) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, campo(cliente.getNombre(), "nombre", 120));
            sentencia.setString(2, campo(cliente.getDireccion(), "dirección", 200));
            sentencia.setString(3, campo(cliente.getTelefono(), "teléfono", 9, 9));
            sentencia.setString(4, campo(cliente.getRut(), "RUT", 9));
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("El cliente ya no existe.");
            }
        } catch (SQLException e) {
            String mensaje = e.getErrorCode() == 1062 ? "El RUT ya está registrado." : "No se pudo guardar el cliente.";
            throw new PersistenciaException(mensaje, e);
        }
    }

    public void eliminar(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM cliente WHERE rut=?")) {
            sentencia.setString(1, rut);
            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("El cliente ya no existe.");
            }
        } catch (SQLException e) {
            String mensaje = e.getErrorCode() == 1451 ? "El cliente tiene despachos asociados." : "No se pudo eliminar el cliente.";
            throw new PersistenciaException(mensaje, e);
        }
    }

    public ClienteDAOImpl() {
    }

    private static String campo(String texto, String nombre, int maximo, int minimo) {
        if (texto == null || texto.isBlank() || texto.trim().length() < minimo || texto.trim().length() > maximo) {
            throw new IllegalArgumentException("Completa " + nombre + " (máximo " + maximo + " caracteres).");
        }
        return texto.trim();

    }

    private static String campo(String texto, String nombre, int maximo) {
        if (texto == null || texto.isBlank() || texto.trim().length() > maximo) {
            throw new IllegalArgumentException("Completa " + nombre + " (máximo " + maximo + " caracteres).");
        }

        return texto.trim();

    }
}
