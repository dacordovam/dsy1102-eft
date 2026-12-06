package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.conexion.ConexionBD;
import org.example.dsy1102eft.exception.DespachoInvalidoException;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.model.Cliente;
import org.example.dsy1102eft.model.Despacho;
import org.example.dsy1102eft.model.DetalleDespacho;
import org.example.dsy1102eft.model.EstadoDespacho;
import org.example.dsy1102eft.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DespachoDAOImpl implements DespachoDAO{
    public List<Despacho> listar() throws PersistenciaException {
        String sql = """
                SELECT d.numero,d.fecha,d.estado,c.rut,c.nombre,c.direccion,c.telefono
                FROM despacho d JOIN cliente c ON c.rut=d.cliente_rut
                ORDER BY d.fecha DESC,d.numero
                """;
        List<Despacho> despachos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                String numero = filas.getString("numero");
                Cliente cliente = new Cliente(filas.getString("rut"), filas.getString("nombre"),
                        filas.getString("direccion"), filas.getString("telefono"));
                despachos.add(new Despacho(numero, filas.getDate("fecha").toLocalDate(), cliente,
                        EstadoDespacho.valueOf(filas.getString("estado")), detalles(conexion, numero, false)));
            }
            return despachos;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el historial de despachos.", e);
        }
    }

    public void crear(String numero, LocalDate fecha, String rut) throws PersistenciaException {
        if (numero == null || numero.isBlank() || numero.trim().length() > 40 || fecha == null) {
            throw new DespachoInvalidoException("Indica un número de despacho válido y una fecha.");
        }
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     "INSERT INTO despacho (numero,fecha,cliente_rut,estado) VALUES (?,?,?,'PENDIENTE')")) {
            sentencia.setString(1, numero.trim());
            sentencia.setDate(2, java.sql.Date.valueOf(fecha));
            sentencia.setString(3, rut);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            String mensaje = "No se pudo crear el despacho.";
            if (e.getErrorCode() == 1062) {
                mensaje = "El número de despacho ya existe.";
            } else if (e.getErrorCode() == 1452) {
                mensaje = "El cliente seleccionado ya no existe.";
            }
            throw new PersistenciaException(mensaje, e);
        }
    }

    public void agregarDetalle(String numero, String codigo, int cantidad) throws PersistenciaException {
        try (Connection conexion = abrirTransaccion(numero)) {
            try {
                Despacho despacho = cargarPendiente(conexion, numero, false);
                Producto producto;
                try (PreparedStatement consulta = conexion.prepareStatement("SELECT * FROM producto WHERE codigo=?")) {
                    consulta.setString(1, codigo);
                    try (ResultSet fila = consulta.executeQuery()) {
                        if (!fila.next()) {
                            throw new DespachoInvalidoException("El producto seleccionado ya no existe.");
                        }
                        producto = ProductoDAOImpl.leerProducto(fila);
                    }
                }
                boolean existe = false;
                for (DetalleDespacho linea : despacho.getDetalles()) {
                    if (linea.getProducto().getCodigo().equals(codigo)) {
                        existe = true;
                        break;
                    }
                }
                DetalleDespacho detalle = despacho.agregarDetalle(producto, cantidad);
                if (existe) {
                    actualizarCantidad(conexion, numero, codigo, detalle.getCantidad());
                } else {
                    insertarDetalle(conexion, numero, codigo, detalle);
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                deshacer(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo agregar el detalle.", e);
        }
    }

    private void actualizarCantidad(Connection conexion, String numero, String codigo, int cantidad)
            throws SQLException {
        String sql = "UPDATE detalle_despacho SET cantidad=? WHERE despacho_numero=? AND producto_codigo=?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, cantidad);
            sentencia.setString(2, numero);
            sentencia.setString(3, codigo);
            sentencia.executeUpdate();
        }
    }

    private void insertarDetalle(Connection conexion, String numero, String codigo, DetalleDespacho detalle)
            throws SQLException {
        String sql = "INSERT INTO detalle_despacho (despacho_numero,producto_codigo,cantidad,precio_unitario) VALUES (?,?,?,?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, numero);
            sentencia.setString(2, codigo);
            sentencia.setInt(3, detalle.getCantidad());
            sentencia.setDouble(4, detalle.getPrecioUnitario());
            sentencia.executeUpdate();
        }
    }

    public void quitarDetalle(String numero, String codigo) throws PersistenciaException {
        try (Connection conexion = abrirTransaccion(numero)) {
            try (PreparedStatement sentencia = conexion.prepareStatement(
                    "DELETE FROM detalle_despacho WHERE despacho_numero=? AND producto_codigo=?")) {
                sentencia.setString(1, numero);
                sentencia.setString(2, codigo);
                sentencia.executeUpdate();
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                deshacer(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo quitar el detalle.", e);
        }
    }

    public void confirmar(String numero) throws PersistenciaException, StockInsuficienteException {
        try (Connection conexion = abrirTransaccion(numero)) {
            try {
                Despacho despacho = cargarPendiente(conexion, numero, true);
                despacho.confirmarDespacho();
                try (PreparedStatement sentencia = conexion.prepareStatement("UPDATE producto SET stock=? WHERE codigo=?")) {
                    for (DetalleDespacho detalle : despacho.getDetalles()) {
                        sentencia.setInt(1, detalle.getProducto().getStock());
                        sentencia.setString(2, detalle.getProducto().getCodigo());
                        sentencia.executeUpdate();
                    }
                }
                cambiarEstado(conexion, numero, despacho.getEstado());
                conexion.commit();
            } catch (SQLException | StockInsuficienteException | RuntimeException e) {
                deshacer(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo confirmar el despacho.", e);
        }
    }

    public void cancelar(String numero) throws PersistenciaException {
        try (Connection conexion = abrirTransaccion(numero)) {
            try {
                Despacho despacho = cargarPendiente(conexion, numero, false);
                despacho.cancelarDespacho();
                cambiarEstado(conexion, numero, despacho.getEstado());
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                deshacer(conexion, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cancelar el despacho.", e);
        }
    }

    private Despacho cargarPendiente(Connection conexion, String numero, boolean bloquearProductos)
            throws SQLException {
        String sql = """
                SELECT d.fecha,c.rut,c.nombre,c.direccion,c.telefono
                FROM despacho d JOIN cliente c ON c.rut=d.cliente_rut WHERE d.numero=?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, numero);
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new DespachoInvalidoException("No existe el despacho.");
                }
                Cliente cliente = new Cliente(fila.getString("rut"), fila.getString("nombre"),
                        fila.getString("direccion"), fila.getString("telefono"));
                return new Despacho(numero, fila.getDate("fecha").toLocalDate(), cliente,
                        EstadoDespacho.PENDIENTE, detalles(conexion, numero, bloquearProductos));
            }
        }
    }

    private List<DetalleDespacho> detalles(Connection conexion, String numero, boolean bloquearProductos) throws SQLException {
        List<DetalleDespacho> detalles = new ArrayList<>();
        String sql = """
                SELECT p.*,d.cantidad,d.precio_unitario
                FROM detalle_despacho d JOIN producto p ON p.codigo=d.producto_codigo
                WHERE d.despacho_numero=? ORDER BY p.codigo
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(bloquearProductos ? sql + " FOR UPDATE" : sql)) {
            consulta.setString(1, numero);
            try (ResultSet filas = consulta.executeQuery()) {
                while (filas.next()) {
                    detalles.add(new DetalleDespacho(filas.getDouble("precio_unitario"), filas.getInt("cantidad"),
                            ProductoDAOImpl.leerProducto(filas)));
                }
            }
        }
        return detalles;
    }

    private Connection abrirTransaccion(String numero) throws SQLException {
        Connection conexion = ConexionBD.getConnection();
        try {
            conexion.setAutoCommit(false);
            exigirPendiente(conexion, numero);
            return conexion;
        } catch (SQLException | RuntimeException e) {
            deshacer(conexion, e);
            try {
                conexion.close();
            } catch (SQLException errorCierre) {
                e.addSuppressed(errorCierre);
            }
            throw e;
        }
    }

    private void deshacer(Connection conexion, Exception error) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            error.addSuppressed(errorRollback);
        }
    }

    private void exigirPendiente(Connection conexion, String numero) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("SELECT estado FROM despacho WHERE numero=? FOR UPDATE")) {
            consulta.setString(1, numero);
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new DespachoInvalidoException("No existe el despacho.");
                }
                if (EstadoDespacho.valueOf(fila.getString("estado")) != EstadoDespacho.PENDIENTE) {
                    throw new DespachoInvalidoException("Solo se pueden modificar despachos pendientes.");
                }
            }
        }
    }

    private void cambiarEstado(Connection conexion, String numero, EstadoDespacho estado) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("UPDATE despacho SET estado=? WHERE numero=?")) {
            sentencia.setString(1, estado.name());
            sentencia.setString(2, numero);
            sentencia.executeUpdate();
        }
    }
}
