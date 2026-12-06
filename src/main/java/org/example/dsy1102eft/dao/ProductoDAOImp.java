package org.example.dsy1102eft.dao;

import org.example.dsy1102eft.conexion.ConexionBD;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.exception.ProductoDuplicadoException;
import org.example.dsy1102eft.exception.ProductoNoEncontradoException;
import org.example.dsy1102eft.model.AguaEmbotellada;
import org.example.dsy1102eft.model.BebidaCarbonatada;
import org.example.dsy1102eft.model.BebidaNatural;
import org.example.dsy1102eft.model.Producto;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImp implements ProductoDAO {
    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement("SELECT * FROM producto ORDER BY codigo");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                productos.add(leerProducto(filas));
            }
            return productos;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron consultar los productos.", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        String valores;
        if (producto instanceof BebidaCarbonatada) {
            valores = "?, ?, ?, ?, ?, ?, NULL, NULL, NULL, NULL, ?, ?";
        } else if (producto instanceof BebidaNatural) {
            valores = "?, ?, ?, ?, NULL, NULL, ?, ?, NULL, NULL, ?, ?";
        } else if (producto instanceof AguaEmbotellada) {
            valores = "?, ?, ?, ?, NULL, NULL, NULL, NULL, ?, ?, ?, ?";
        } else {
            throw new IllegalArgumentException("Tipo de producto no admitido.");
        }
        String sql = "INSERT INTO producto (nombre, precio, volumen_ml, categoria, gasificacion, sabor, "
                + "porcentaje_fruta, conservantes, tipo_agua, origen, codigo, stock) VALUES (" + valores + ")";
        String buscarCodigo = "SELECT codigo FROM producto WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(buscarCodigo);
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            consulta.setString(1, producto.getCodigo());
            try (ResultSet filas = consulta.executeQuery()) {
                if (filas.next()) {
                    throw new ProductoDuplicadoException("Ya existe el código " + producto.getCodigo());
                }
            }
            asignarCampos(sentencia, producto);
            sentencia.setInt(8, producto.getStock());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, volumen_ml = ?, categoria = ?, ";
        if (producto instanceof BebidaCarbonatada) {
            sql += "gasificacion = ?, sabor = ?, porcentaje_fruta = NULL, conservantes = NULL, "
                    + "tipo_agua = NULL, origen = NULL";
        } else if (producto instanceof BebidaNatural) {
            sql += "gasificacion = NULL, sabor = NULL, porcentaje_fruta = ?, conservantes = ?, "
                    + "tipo_agua = NULL, origen = NULL";
        } else if (producto instanceof AguaEmbotellada) {
            sql += "gasificacion = NULL, sabor = NULL, porcentaje_fruta = NULL, conservantes = NULL, "
                    + "tipo_agua = ?, origen = ?";
        } else {
            throw new IllegalArgumentException("Tipo de producto no admitido.");
        }
        sql += " WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarCampos(sentencia, producto);
            comprobarExistencia(sentencia.executeUpdate(), producto.getCodigo());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String buscarDespachos = "SELECT producto_codigo FROM detalle_despacho WHERE producto_codigo = ?";
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(buscarDespachos);
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            consulta.setString(1, codigo);
            try (ResultSet filas = consulta.executeQuery()) {
                if (filas.next()) {
                    throw new PersistenciaException("El producto está asociado a un despacho.");
                }
            }
            sentencia.setString(1, codigo);
            comprobarExistencia(sentencia.executeUpdate(), codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    @Override
    public void ingresarProduccion(String codigo, int cantidad) throws PersistenciaException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de producción debe ser mayor que cero.");
        }
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement("UPDATE producto SET stock=stock+? WHERE codigo=?")) {
            sentencia.setInt(1, cantidad);
            sentencia.setString(2, codigo);
            comprobarExistencia(sentencia.executeUpdate(), codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la producción.", e);
        }
    }

    private static void comprobarExistencia(int filas, String codigo) {
        if (filas == 0) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigo);
        }
    }

    static Producto leerProducto(ResultSet fila) throws SQLException {
        String codigo = fila.getString("codigo");
        String nombre = fila.getString("nombre");
        double precio = fila.getDouble("precio");
        int stock = fila.getInt("stock");
        int volumen = fila.getInt("volumen_ml");
        String categoria = fila.getString("categoria");
        if ("Carbonatada".equals(categoria)) {
            return new BebidaCarbonatada(codigo, nombre, precio, stock, volumen,
                    fila.getDouble("gasificacion"), fila.getString("sabor"));
        }
        if ("Natural".equals(categoria)) {
            return new BebidaNatural(codigo, nombre, precio, stock, volumen,
                    fila.getDouble("porcentaje_fruta"), fila.getBoolean("conservantes"));
        }
        if ("Agua".equals(categoria)) {
            return new AguaEmbotellada(codigo, nombre, precio, stock, volumen,
                    fila.getString("tipo_agua"), fila.getString("origen"));
        }
        throw new SQLException("Categoría desconocida para " + codigo);
    }

    private static void asignarCampos(PreparedStatement sentencia, Producto producto) throws SQLException {
        sentencia.setString(1, producto.getNombre());
        sentencia.setDouble(2, producto.getPrecioUnitario());
        sentencia.setInt(3, producto.getVolumenMl());

        if (producto instanceof BebidaCarbonatada) {
            BebidaCarbonatada bebida = (BebidaCarbonatada) producto;
            sentencia.setString(4, "Carbonatada");
            sentencia.setDouble(5, bebida.getNivelGasificacion());
            sentencia.setString(6, obligatorio(bebida.getSabor(), "sabor"));
        } else if (producto instanceof BebidaNatural) {
            BebidaNatural bebida = (BebidaNatural) producto;
            sentencia.setString(4, "Natural");
            sentencia.setDouble(5, porcentaje(bebida.getPorcentajeFruta(), "porcentaje de fruta"));
            sentencia.setBoolean(6, bebida.isContieneConservantes());
        } else if (producto instanceof AguaEmbotellada) {
            AguaEmbotellada agua = (AguaEmbotellada) producto;
            sentencia.setString(4, "Agua");
            String tipo = obligatorio(agua.getTipoAgua(), "tipo de agua");
            if ("purificada".equalsIgnoreCase(tipo)) {
                sentencia.setString(5, "purificada");
            } else if ("mineral".equalsIgnoreCase(tipo)) {
                sentencia.setString(5, "mineral");
            } else if ("saborizada".equalsIgnoreCase(tipo)) {
                sentencia.setString(5, "saborizada");
            } else {
                throw new IllegalArgumentException("Tipo de agua inválido.");
            }
            sentencia.setString(6, obligatorio(agua.getOrigen(), "origen"));
        } else {
            throw new IllegalArgumentException("Tipo de producto no admitido.");
        }
        sentencia.setString(7, producto.getCodigo());
    }

    private static double porcentaje(double valor, String campo) {
        if (!(valor >= 0 && valor <= 100)) {
            throw new IllegalArgumentException("El campo " + campo + " debe estar entre 0 y 100.");
        }
        return valor;
    }

    private static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.trim().length() > 120) {
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        }
        return valor.trim();
    }
}
