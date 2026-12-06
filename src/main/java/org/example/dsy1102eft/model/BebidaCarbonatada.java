package org.example.dsy1102eft.model;

public class BebidaCarbonatada extends Producto {
    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada(String codigo, String nombre, double precioUnitario,
                             int stock, int volumenMl, double nivelGasificacion,
                             String sabor) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.nivelGasificacion = nivelGasificacion;
        this.sabor = sabor;
    }

    public double getNivelGasificacion() {
        return nivelGasificacion;
    }

    public void setNivelGasificacion(double nivelGasificacion) {
        this.nivelGasificacion = nivelGasificacion;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    @Override
    public double calcularPrecio() {
        double precioBase = getPrecioUnitario();
        double recargo = precioBase * (nivelGasificacion / 100.0);
        return precioBase + recargo;
    }

    @Override
    public String obtenerDescripcion() {
        return getNombre() + " (" + sabor + ")";
    }
}
