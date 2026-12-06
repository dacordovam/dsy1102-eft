package org.example.dsy1102eft.model;

public class DetalleDespacho {

    private Producto producto;
    private int cantidad;
    private  double precioUnitario;

    public DetalleDespacho(Producto producto) {
        this.producto = producto;
    }

    public DetalleDespacho(double precioUnitario, int cantidad, Producto producto) {
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.producto = producto;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public double calcularSubtotal(){
        double subtotal = 0;
        return subtotal;
    }

    public int validarCantidad(){
        int validarCantidad = 0;
        return validarCantidad;
    }

}
