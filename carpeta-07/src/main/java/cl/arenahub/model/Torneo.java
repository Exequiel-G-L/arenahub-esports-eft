package cl.arenahub.model;

import cl.arenahub.exception.ReglaNegocioException;
import cl.arenahub.exception.ValidacionException;
import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.model.enums.Videojuego;
import cl.arenahub.util.ValidadorUtil;

import java.util.Objects;

public abstract class Torneo implements GestionableTorneo {
    private final String codigo;
    private String nombre;
    private Videojuego videojuego;
    private int anioRealizacion;
    private int cantidadRondas;
    private EstadoTorneo estado;
    private Jugador jugador;

    protected Torneo(String codigo, String nombre, Videojuego videojuego, int anioRealizacion,
                     int cantidadRondas, EstadoTorneo estado, Jugador jugador) {
        ValidadorUtil.validarTextoObligatorio(codigo, "Código");
        ValidadorUtil.validarTextoObligatorio(nombre, "Nombre del torneo");
        ValidadorUtil.validarNoNulo(videojuego, "Videojuego");
        ValidadorUtil.validarRango(anioRealizacion, ValidadorUtil.ANIO_MIN, ValidadorUtil.ANIO_MAX,
                "Año de realización");
        ValidadorUtil.validarRango(cantidadRondas, ValidadorUtil.RONDAS_MIN, ValidadorUtil.RONDAS_MAX,
                "Cantidad de rondas");
        ValidadorUtil.validarNoNulo(estado, "Estado");
        ValidadorUtil.validarNoNulo(jugador, "Jugador");
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.videojuego = videojuego;
        this.anioRealizacion = anioRealizacion;
        this.cantidadRondas = cantidadRondas;
        this.estado = estado;
        this.jugador = jugador;
    }

    @Override
    public abstract double calcularCostoInscripcion();

    @Override
    public abstract String getTipo();

    public double calcularCostoInscripcion(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new ValidacionException(
                    "El porcentaje de descuento debe estar entre 0 y 100.");
        }
        return calcularCostoInscripcion() * (1 - porcentajeDescuento / 100.0);
    }

    @Override
    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    @Override
    public boolean estaActivo() {
        return estado != EstadoTorneo.FINALIZADO;
    }

    @Override
    public String obtenerResumen() {
        return codigo + " | " + getTipo() + " | " + nombre + " | " + videojuego
                + " | " + estado + " | $" + String.format("%,.0f", calcularCostoInscripcion());
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        ValidadorUtil.validarTextoObligatorio(nombre, "Nombre del torneo");
        this.nombre = nombre.trim();
    }

    public Videojuego getVideojuego() {
        return videojuego;
    }

    public void setVideojuego(Videojuego videojuego) {
        ValidadorUtil.validarNoNulo(videojuego, "Videojuego");
        this.videojuego = videojuego;
    }

    public int getAnioRealizacion() {
        return anioRealizacion;
    }

    public void setAnioRealizacion(int anioRealizacion) {
        ValidadorUtil.validarRango(anioRealizacion, ValidadorUtil.ANIO_MIN, ValidadorUtil.ANIO_MAX,
                "Año de realización");
        this.anioRealizacion = anioRealizacion;
    }

    public int getCantidadRondas() {
        return cantidadRondas;
    }

    public void setCantidadRondas(int cantidadRondas) {
        ValidadorUtil.validarRango(cantidadRondas, ValidadorUtil.RONDAS_MIN, ValidadorUtil.RONDAS_MAX,
                "Cantidad de rondas");
        this.cantidadRondas = cantidadRondas;
    }

    public EstadoTorneo getEstado() {
        return estado;
    }

    public void setEstado(EstadoTorneo nuevoEstado) {
        ValidadorUtil.validarNoNulo(nuevoEstado, "Estado");
        if (nuevoEstado == this.estado) {
            return;
        }
        if (this.estado.esFinal() || nuevoEstado != this.estado.siguiente()) {
            throw new ReglaNegocioException("Transición de estado inválida: de " + this.estado.name()
                    + " a " + nuevoEstado.name() + ". Los estados solo avanzan en orden estricto.");
        }
        this.estado = nuevoEstado;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        ValidadorUtil.validarNoNulo(jugador, "Jugador");
        this.jugador = jugador;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Torneo)) {
            return false;
        }
        return codigo.equals(((Torneo) otro).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return obtenerResumen();
    }
}
