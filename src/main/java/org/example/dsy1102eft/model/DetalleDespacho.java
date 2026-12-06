package org.example.dsy1102eft.model;

public class DetalleDespacho {

    private Producto producto;
    private int cantidad;
    private  double precioUnitario;

    public DetalleDespacho(Producto producto) {
        this.producto = producto;
    }

    public DetalleDespacho(double precioUnitario, int cantidad, Producto producto) {
        setPrecioUnitario(precioUnitario);
        setCantidad(cantidad);
        this.producto = producto;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (!Double.isFinite(precioUnitario) || precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio del detalle debe ser positivo.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del detalle debe ser positiva.");
        }
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public double calcularSubtotal() { return validarCantidad() * precioUnitario;}

    public int validarCantidad(){
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del detalle debe ser positiva.");
        }
        return cantidad;
    }

}
