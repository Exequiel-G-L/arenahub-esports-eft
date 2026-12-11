package cl.arenahub.dao;

import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.model.Torneo;
import cl.arenahub.model.TorneoIndividual;
import cl.arenahub.model.TorneoPorEquipos;
import cl.arenahub.model.TorneoRelampago;
import cl.arenahub.model.enums.EstadoTorneo;

import java.util.List;
import java.util.Optional;

public interface TorneoDAO {

    String TIPO_INDIVIDUAL = "INDIVIDUAL";
    String TIPO_EQUIPOS = "EQUIPOS";
    String TIPO_RELAMPAGO = "RELAMPAGO";

    List<Torneo> obtenerTodos() throws PersistenciaException;

    List<Torneo> obtenerPorJugador(String rutJugador) throws PersistenciaException;

    Optional<Torneo> buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Torneo torneo) throws PersistenciaException;

    void actualizar(Torneo torneo) throws PersistenciaException;

    void actualizarEstado(String codigo, EstadoTorneo nuevoEstado) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    boolean existePorCodigo(String codigo) throws PersistenciaException;

    static String tipoDe(Torneo torneo) {
        if (torneo instanceof TorneoIndividual) {
            return TIPO_INDIVIDUAL;
        }
        if (torneo instanceof TorneoPorEquipos) {
            return TIPO_EQUIPOS;
        }
        if (torneo instanceof TorneoRelampago) {
            return TIPO_RELAMPAGO;
        }
        throw new IllegalArgumentException("Tipo de torneo no soportado: " + torneo.getClass().getName());
    }
}
