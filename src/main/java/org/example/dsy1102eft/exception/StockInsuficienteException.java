package org.example.dsy1102eft.exception;
//Define una clase cuando no hay disponibilidad sificiente

public class StockInsuficienteException extends Exception{
    public StockInsuficienteException(String mensaje){
        super(mensaje);
    }
}
