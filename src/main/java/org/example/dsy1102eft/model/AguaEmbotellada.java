package org.example.dsy1102eft.model;

public class AguaEmbotellada extends Producto {
    private String tipoAgua;
    private String origen;

    public AguaEmbotellada(String codigo,
                           String nombre,
                           double precioUnitario,
                           int stock,
                           int volumenMl,
                           String tipoAgua,
                           String origen) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.tipoAgua = tipoAgua;
        this.origen = origen;
    }

    public String getTipoAgua() {
        return tipoAgua;
    }

    public void setTipoAgua(String tipoAgua) {
        this.tipoAgua = tipoAgua;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    @Override
    public double calcularPrecio() {
        double precioBase = getPrecioUnitario();
        if ("purificada".equals(tipoAgua)){
            return precioBase;
        }
        if ("mineral".equals(tipoAgua)){
            return precioBase + 100;
        }
        if ("saborizada".equals(tipoAgua)) {
        return precioBase + 200;
        }
        throw new IllegalArgumentException("Tipo de agua invalido: " + tipoAgua);
    }

    @Override
    public String obtenerDescripcion() {
        return getNombre() + " (" + tipoAgua + ")";
    }
}
