package org.example.dsy1102eft.model;

import org.example.dsy1102eft.exception.StockInsuficienteException;

public abstract class Producto {
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private int volumenMl;

    public Producto(String codigo,
                    String nombre,
                    double precioUnitario,
                    int stock,
                    int volumenMl) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioUnitario(precioUnitario);
        setStock(stock);
        setVolumenMl(volumenMl);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        this.volumenMl = volumenMl;
    }

    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    public void agregarStock(int cantidad) {
        if (cantidad > 0) {
            stock = stock + cantidad;
        }
    }

    public void descontarStock(int cantidad)
            throws StockInsuficienteException {
        if (cantidad > stock) {
            throw new StockInsuficienteException("La cantidad supera el stock disponible.");
        }
        if (cantidad > 0) {

            stock = stock - cantidad;
        }
    }
}
