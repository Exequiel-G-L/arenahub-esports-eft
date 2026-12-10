package cl.arenahub.model;

public interface GestionableTorneo {
    double calcularCostoInscripcion();

    void avanzarEstado();

    boolean estaActivo();

    String getTipo();

    String obtenerResumen();
}
