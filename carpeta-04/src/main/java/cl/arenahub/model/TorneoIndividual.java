package cl.arenahub.model;

import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.model.enums.ModalidadDesempate;
import cl.arenahub.model.enums.Videojuego;
import cl.arenahub.util.ValidadorUtil;

public class TorneoIndividual extends Torneo {
    public static final String TIPO = "Individual";
    private static final double COSTO_BASE = 5_000;
    private static final double RECARGO_ELO_ALTO = 2_000;
    private static final double DESCUENTO_MUERTE_SUBITA = 1_000;
    private static final int UMBRAL_ELO = 1_500;

    private int eloMinimo;
    private ModalidadDesempate modalidadDesempate;

    public TorneoIndividual(String codigo, String nombre, Videojuego videojuego, int anioRealizacion,
                            int cantidadRondas, EstadoTorneo estado, Jugador jugador,
                            int eloMinimo, ModalidadDesempate modalidadDesempate) {
        super(validarCodigo(codigo), nombre, videojuego, anioRealizacion, cantidadRondas, estado, jugador);
        ValidadorUtil.validarRango(eloMinimo, ValidadorUtil.ELO_MIN, ValidadorUtil.ELO_MAX, "ELO mínimo");
        ValidadorUtil.validarNoNulo(modalidadDesempate, "Modalidad de desempate");
        this.eloMinimo = eloMinimo;
        this.modalidadDesempate = modalidadDesempate;
    }

    private static String validarCodigo(String codigo) {
        ValidadorUtil.validarCodigoIndividualOEquipos(codigo);
        return codigo;
    }

    @Override
    public double calcularCostoInscripcion() {
        double costo = COSTO_BASE;
        if (eloMinimo > UMBRAL_ELO) {
            costo += RECARGO_ELO_ALTO;
        }
        if (modalidadDesempate == ModalidadDesempate.MUERTE_SUBITA) {
            costo -= DESCUENTO_MUERTE_SUBITA;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getEloMinimo() {
        return eloMinimo;
    }

    public void setEloMinimo(int eloMinimo) {
        ValidadorUtil.validarRango(eloMinimo, ValidadorUtil.ELO_MIN, ValidadorUtil.ELO_MAX, "ELO mínimo");
        this.eloMinimo = eloMinimo;
    }

    public ModalidadDesempate getModalidadDesempate() {
        return modalidadDesempate;
    }

    public void setModalidadDesempate(ModalidadDesempate modalidadDesempate) {
        ValidadorUtil.validarNoNulo(modalidadDesempate, "Modalidad de desempate");
        this.modalidadDesempate = modalidadDesempate;
    }
}
