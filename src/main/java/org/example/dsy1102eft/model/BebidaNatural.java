package org.example.dsy1102eft.model;

public class BebidaNatural extends Producto {
    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural(String codigo, String nombre,
                         double precioUnitario,
                         int stock,
                         int volumenMl,
                         double porcentajeFruta,
                         boolean contieneConservantes) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.porcentajeFruta = porcentajeFruta;
        this.contieneConservantes = contieneConservantes;
    }

    public double getPorcentajeFruta() {
        return porcentajeFruta;
    }

    public void setPorcentajeFruta(double porcentajeFruta) {
        this.porcentajeFruta = porcentajeFruta;
    }

    public boolean isContieneConservantes() {
        return contieneConservantes;
    }

    public void setContieneConservantes(boolean contieneConservantes) {
        this.contieneConservantes = contieneConservantes;
    }


    @Override
    public double calcularPrecio() {
        double precioBase = getPrecioUnitario();
        double recargo = precioBase * (porcentajeFruta / 100.0);
        return precioBase +  recargo;
    }

    @Override
    public String obtenerDescripcion() {
        return getNombre() + " (" + porcentajeFruta + "% de fruta)";
    }
}
