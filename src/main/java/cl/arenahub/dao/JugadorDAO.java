package cl.arenahub.dao;

import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.model.Jugador;

import java.util.List;

public interface JugadorDAO {

    List<Jugador> obtenerTodos() throws PersistenciaException;

    Jugador buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Jugador jugador) throws PersistenciaException;

    void actualizar(Jugador jugador) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;

    boolean existePorRut(String rut) throws PersistenciaException;

    int contarTorneosAsociados(String rut) throws PersistenciaException;
}
