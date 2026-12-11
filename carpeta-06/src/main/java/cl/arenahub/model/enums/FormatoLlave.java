package cl.arenahub.model.enums;

public enum FormatoLlave {
    ELIMINACION_DIRECTA("Eliminación directa"),
    DOBLE_ELIMINACION("Doble eliminación"),
    FASE_GRUPOS("Fase de grupos");

    private final String nombreVisible;

    FormatoLlave(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
