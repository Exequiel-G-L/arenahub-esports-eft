package cl.arenahub.model;

import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.model.enums.ServidorRegional;
import cl.arenahub.model.enums.Videojuego;
import cl.arenahub.util.ValidadorUtil;

public class TorneoRelampago extends Torneo {
    public static final String TIPO = "Relámpago";
    private static final double COSTO_BASE = 10_000;
    private static final double COSTO_POR_RONDA = 1_500;

    private int duracionMaximaMinutos;
    private ServidorRegional servidorRegional;

    public TorneoRelampago(String codigo, String nombre, Videojuego videojuego, int anioRealizacion,
                           int cantidadRondas, EstadoTorneo estado, Jugador jugador,
                           int duracionMaximaMinutos, ServidorRegional servidorRegional) {
        super(validarCodigo(codigo), nombre, videojuego, anioRealizacion, cantidadRondas, estado, jugador);
        ValidadorUtil.validarRango(duracionMaximaMinutos, ValidadorUtil.DURACION_MIN,
                ValidadorUtil.DURACION_MAX, "Duración máxima (minutos)");
        ValidadorUtil.validarNoNulo(servidorRegional, "Servidor regional");
        this.duracionMaximaMinutos = duracionMaximaMinutos;
        this.servidorRegional = servidorRegional;
    }

    private static String validarCodigo(String codigo) {
        ValidadorUtil.validarCodigoRelampago(codigo);
        return codigo;
    }

    @Override
    public double calcularCostoInscripcion() {
        return COSTO_BASE + (COSTO_POR_RONDA * getCantidadRondas());
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getDuracionMaximaMinutos() {
        return duracionMaximaMinutos;
    }

    public void setDuracionMaximaMinutos(int duracionMaximaMinutos) {
        ValidadorUtil.validarRango(duracionMaximaMinutos, ValidadorUtil.DURACION_MIN,
                ValidadorUtil.DURACION_MAX, "Duración máxima (minutos)");
        this.duracionMaximaMinutos = duracionMaximaMinutos;
    }

    public ServidorRegional getServidorRegional() {
        return servidorRegional;
    }

    public void setServidorRegional(ServidorRegional servidorRegional) {
        ValidadorUtil.validarNoNulo(servidorRegional, "Servidor regional");
        this.servidorRegional = servidorRegional;
    }
}
