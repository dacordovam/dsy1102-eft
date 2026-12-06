package org.example.dsy1102eft.exception;

public class PersistenciaException extends Exception {
    public PersistenciaException(String message) {
        super(message);
    }
    public PersistenciaException(String message, Throwable causa) {
        super(message, causa);
    }
}
