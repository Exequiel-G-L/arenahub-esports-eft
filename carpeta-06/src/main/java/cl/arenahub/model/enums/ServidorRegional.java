package cl.arenahub.model.enums;

public enum ServidorRegional {
    LAS("LAS - Latinoamérica Sur"),
    LAN("LAN - Latinoamérica Norte"),
    BR("BR - Brasil");

    private final String nombreVisible;

    ServidorRegional(String nombreVisible) {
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
