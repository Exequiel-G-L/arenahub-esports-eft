package cl.arenahub.model.enums;

import cl.arenahub.exception.ReglaNegocioException;

public enum EstadoTorneo {
    PROGRAMADO("Programado"),
    EN_INSCRIPCION("En inscripción"),
    EN_CURSO("En curso"),
    FINALIZADO("Finalizado");

    private final String nombreVisible;

    EstadoTorneo(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public boolean esFinal() {
        return this == FINALIZADO;
    }

    public EstadoTorneo siguiente() {
        if (esFinal()) {
            throw new ReglaNegocioException("El estado FINALIZADO no tiene un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
