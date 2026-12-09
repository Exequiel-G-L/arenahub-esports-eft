package cl.arenahub.model.enums;

public enum ModalidadDesempate {
    MUERTE_SUBITA("Muerte súbita"),
    DIFERENCIA_PUNTOS("Diferencia de puntos"),
    TIEMPO("Tiempo");

    private final String nombreVisible;

    ModalidadDesempate(String nombreVisible) {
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
