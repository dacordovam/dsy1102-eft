package org.example.dsy1102eft.model;

import org.example.dsy1102eft.exception.DespachoInvalidoException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.service.DespachoService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Despacho {
    private final String numeroDespacho;
    private final LocalDate fecha;
    private final Cliente cliente;
    private final List<DetalleDespacho> detalles;
    private EstadoDespacho estado;

    public Despacho(String numeroDespacho, LocalDate fecha, Cliente cliente) {
        this(numeroDespacho, fecha, cliente, EstadoDespacho.PENDIENTE, List.of());
    }

    public Despacho(String numeroDespacho, LocalDate fecha, Cliente cliente, EstadoDespacho estado,
                    List<DetalleDespacho> detalles) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.estado = estado;
        this.detalles = new ArrayList<>(detalles);
    }

    public String getNumeroDespacho() { return numeroDespacho; }
    public LocalDate getFecha() { return fecha; }
    public Cliente getCliente() { return cliente; }
    public EstadoDespacho getEstado() { return estado; }
    public List<DetalleDespacho> getDetalles() { return List.copyOf(detalles); }

    public void exigirPendiente() {
        if (estado != EstadoDespacho.PENDIENTE) {
            throw new DespachoInvalidoException("Solo se pueden modificar despachos pendientes.");
        }
    }

    public DetalleDespacho agregarDetalle(Producto producto, int cantidad) {
        exigirPendiente();
        if (cantidad <= 0) {
            throw new DespachoInvalidoException("La cantidad debe ser positiva.");
        }
        for (DetalleDespacho detalle : detalles) {
            if (detalle.getProducto().getCodigo().equals(producto.getCodigo())) {
                if (cantidad > Integer.MAX_VALUE - detalle.getCantidad()) {
                    throw new DespachoInvalidoException("La cantidad supera el máximo permitido.");
                }
                detalle.setCantidad(detalle.getCantidad() + cantidad);
                return detalle;
            }
        }
        DetalleDespacho detalle = new DetalleDespacho(producto.calcularPrecio(), cantidad, producto);
        detalles.add(detalle);
        return detalle;
    }

    public int calcularTotalUnidades() {
        int total = 0;
        for (DetalleDespacho detalle : detalles) {
            total += detalle.getCantidad();
        }
        return total;
    }

    public double calcularTotal() {
        double total = 0;
        for (DetalleDespacho detalle : detalles) {
            total += detalle.calcularSubtotal();
        }
        return total;
    }

    public void confirmarDespacho() throws StockInsuficienteException {
        exigirPendiente();
        new DespachoService().validarDisponibilidad(detalles);
        for (DetalleDespacho detalle : detalles) {
            detalle.getProducto().descontarStock(detalle.getCantidad());
        }
        estado = EstadoDespacho.CONFIRMADO;
    }

    public void cancelarDespacho() {
        exigirPendiente();
        estado = EstadoDespacho.CANCELADO;
    }
}


