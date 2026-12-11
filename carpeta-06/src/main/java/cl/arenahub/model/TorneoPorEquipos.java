package cl.arenahub.model;

import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.model.enums.FormatoLlave;
import cl.arenahub.model.enums.Videojuego;
import cl.arenahub.util.ValidadorUtil;

public class TorneoPorEquipos extends Torneo {
    public static final String TIPO = "Por Equipos";
    private static final double COSTO_BASE = 25_000;
    private static final double RECARGO_FASE_GRUPOS = 5_000;

    private int integrantesTitulares;
    private FormatoLlave formatoLlave;

    public TorneoPorEquipos(String codigo, String nombre, Videojuego videojuego, int anioRealizacion,
                            int cantidadRondas, EstadoTorneo estado, Jugador jugador,
                            int integrantesTitulares, FormatoLlave formatoLlave) {
        super(validarCodigo(codigo), nombre, videojuego, anioRealizacion, cantidadRondas, estado, jugador);
        ValidadorUtil.validarRango(integrantesTitulares, ValidadorUtil.INTEGRANTES_MIN,
                ValidadorUtil.INTEGRANTES_MAX, "Integrantes titulares");
        ValidadorUtil.validarNoNulo(formatoLlave, "Formato de llave");
        this.integrantesTitulares = integrantesTitulares;
        this.formatoLlave = formatoLlave;
    }

    private static String validarCodigo(String codigo) {
        ValidadorUtil.validarCodigoIndividualOEquipos(codigo);
        return codigo;
    }

    @Override
    public double calcularCostoInscripcion() {
        double costo = COSTO_BASE;
        if (formatoLlave == FormatoLlave.FASE_GRUPOS) {
            costo += RECARGO_FASE_GRUPOS;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getIntegrantesTitulares() {
        return integrantesTitulares;
    }

    public void setIntegrantesTitulares(int integrantesTitulares) {
        ValidadorUtil.validarRango(integrantesTitulares, ValidadorUtil.INTEGRANTES_MIN,
                ValidadorUtil.INTEGRANTES_MAX, "Integrantes titulares");
        this.integrantesTitulares = integrantesTitulares;
    }

    public FormatoLlave getFormatoLlave() {
        return formatoLlave;
    }

    public void setFormatoLlave(FormatoLlave formatoLlave) {
        ValidadorUtil.validarNoNulo(formatoLlave, "Formato de llave");
        this.formatoLlave = formatoLlave;
    }
}
