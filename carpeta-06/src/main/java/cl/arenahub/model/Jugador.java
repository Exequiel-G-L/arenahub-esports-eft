package cl.arenahub.model;

import cl.arenahub.util.ValidadorUtil;

import java.util.Objects;

public class Jugador {
    private String rut;
    private String nombreCompleto;
    private String nickname;
    private String telefono;

    public Jugador(String rut, String nombreCompleto, String nickname, String telefono) {
        ValidadorUtil.validarRut(rut);
        ValidadorUtil.validarTextoObligatorio(nombreCompleto, "Nombre completo");
        ValidadorUtil.validarTextoObligatorio(nickname, "Nickname");
        ValidadorUtil.validarTelefono(telefono);
        this.rut = ValidadorUtil.normalizarRut(rut);
        this.nombreCompleto = nombreCompleto.trim();
        this.nickname = nickname.trim();
        this.telefono = telefono.trim();
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        ValidadorUtil.validarRut(rut);
        this.rut = ValidadorUtil.normalizarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        ValidadorUtil.validarTextoObligatorio(nombreCompleto, "Nombre completo");
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        ValidadorUtil.validarTextoObligatorio(nickname, "Nickname");
        this.nickname = nickname.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        ValidadorUtil.validarTelefono(telefono);
        this.telefono = telefono.trim();
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Jugador)) {
            return false;
        }
        Jugador jugador = (Jugador) otro;
        return rut.equalsIgnoreCase(jugador.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut.toUpperCase());
    }

    @Override
    public String toString() {
        return nickname + " (" + rut + ")";
    }
}
