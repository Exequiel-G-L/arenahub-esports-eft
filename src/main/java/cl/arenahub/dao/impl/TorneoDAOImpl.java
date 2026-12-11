package cl.arenahub.dao.impl;

import cl.arenahub.dao.TorneoDAO;
import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.model.Jugador;
import cl.arenahub.model.Torneo;
import cl.arenahub.model.TorneoIndividual;
import cl.arenahub.model.TorneoPorEquipos;
import cl.arenahub.model.TorneoRelampago;
import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.model.enums.FormatoLlave;
import cl.arenahub.model.enums.ModalidadDesempate;
import cl.arenahub.model.enums.ServidorRegional;
import cl.arenahub.model.enums.Videojuego;
import cl.arenahub.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TorneoDAOImpl implements TorneoDAO {

    private static final String SQL_INSERTAR = """
            INSERT INTO torneos (codigo, tipo_torneo, nombre, videojuego, anio_realizacion, cantidad_rondas,
                                 estado, rut_jugador, elo_minimo, modalidad_desempate, integrantes_titulares,
                                 formato_llave, duracion_maxima_minutos, servidor_regional)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE torneos
               SET nombre = ?, videojuego = ?, anio_realizacion = ?, cantidad_rondas = ?, estado = ?,
                   rut_jugador = ?, elo_minimo = ?, modalidad_desempate = ?, integrantes_titulares = ?,
                   formato_llave = ?, duracion_maxima_minutos = ?, servidor_regional = ?
             WHERE codigo = ?
            """;

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE torneos SET estado = ? WHERE codigo = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM torneos WHERE codigo = ?";

    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM torneos WHERE codigo = ?";

    private static final String SQL_LISTAR = """
            SELECT t.codigo, t.tipo_torneo, t.nombre, t.videojuego, t.anio_realizacion, t.cantidad_rondas,
                   t.estado, t.elo_minimo, t.modalidad_desempate, t.integrantes_titulares, t.formato_llave,
                   t.duracion_maxima_minutos, t.servidor_regional,
                   j.rut AS jugador_rut, j.nombre_completo AS jugador_nombre,
                   j.nickname AS jugador_nickname, j.telefono AS jugador_telefono
              FROM torneos t
             INNER JOIN jugadores j ON t.rut_jugador = j.rut
             ORDER BY t.codigo
            """;

    private static final String SQL_BUSCAR_POR_CODIGO = """
            SELECT t.codigo, t.tipo_torneo, t.nombre, t.videojuego, t.anio_realizacion, t.cantidad_rondas,
                   t.estado, t.elo_minimo, t.modalidad_desempate, t.integrantes_titulares, t.formato_llave,
                   t.duracion_maxima_minutos, t.servidor_regional,
                   j.rut AS jugador_rut, j.nombre_completo AS jugador_nombre,
                   j.nickname AS jugador_nickname, j.telefono AS jugador_telefono
              FROM torneos t
             INNER JOIN jugadores j ON t.rut_jugador = j.rut
             WHERE t.codigo = ?
            """;

    private static final String SQL_LISTAR_POR_JUGADOR = """
            SELECT t.codigo, t.tipo_torneo, t.nombre, t.videojuego, t.anio_realizacion, t.cantidad_rondas,
                   t.estado, t.elo_minimo, t.modalidad_desempate, t.integrantes_titulares, t.formato_llave,
                   t.duracion_maxima_minutos, t.servidor_regional,
                   j.rut AS jugador_rut, j.nombre_completo AS jugador_nombre,
                   j.nickname AS jugador_nickname, j.telefono AS jugador_telefono
              FROM torneos t
             INNER JOIN jugadores j ON t.rut_jugador = j.rut
             WHERE j.rut = ?
             ORDER BY t.codigo
            """;

    @Override
    public List<Torneo> obtenerTodos() throws PersistenciaException {
        List<Torneo> torneos = new ArrayList<>();
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                torneos.add(mapearTorneo(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los torneos: " + e.getMessage(), e);
        }
        return torneos;
    }

    @Override
    public List<Torneo> obtenerPorJugador(String rutJugador) throws PersistenciaException {
        List<Torneo> torneos = new ArrayList<>();
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_POR_JUGADOR)) {
            sentencia.setString(1, rutJugador);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    torneos.add(mapearTorneo(resultado));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los torneos del jugador " + rutJugador
                    + ": " + e.getMessage(), e);
        }
        return torneos;
    }

    @Override
    public Torneo buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearTorneo(resultado);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el torneo " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Torneo torneo) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            sentencia.setString(1, torneo.getCodigo());
            sentencia.setString(2, TorneoDAO.tipoDe(torneo));
            sentencia.setString(3, torneo.getNombre());
            sentencia.setString(4, torneo.getVideojuego().name());
            sentencia.setInt(5, torneo.getAnioRealizacion());
            sentencia.setInt(6, torneo.getCantidadRondas());
            sentencia.setString(7, torneo.getEstado().name());
            sentencia.setString(8, torneo.getJugador().getRut());
            asignarCamposEspecificos(sentencia, torneo, 9);
            boolean guardado = sentencia.executeUpdate() > 0;
            if (!guardado) {
                throw new PersistenciaException("No se pudo registrar el torneo " + torneo.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el torneo " + torneo.getCodigo()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Torneo torneo) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, torneo.getNombre());
            sentencia.setString(2, torneo.getVideojuego().name());
            sentencia.setInt(3, torneo.getAnioRealizacion());
            sentencia.setInt(4, torneo.getCantidadRondas());
            sentencia.setString(5, torneo.getEstado().name());
            sentencia.setString(6, torneo.getJugador().getRut());
            asignarCamposEspecificos(sentencia, torneo, 7);
            sentencia.setString(13, torneo.getCodigo());
            boolean actualizado = sentencia.executeUpdate() > 0;
            if (!actualizado) {
                throw new PersistenciaException("No se encontró el torneo " + torneo.getCodigo() + " para actualizarlo.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el torneo " + torneo.getCodigo()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoTorneo nuevoEstado) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            sentencia.setString(1, nuevoEstado.name());
            sentencia.setString(2, codigo);
            boolean actualizado = sentencia.executeUpdate() > 0;
            if (!actualizado) {
                throw new PersistenciaException("No se encontró el torneo " + codigo + " para cambiar su estado.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado del torneo " + codigo
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setString(1, codigo);
            boolean eliminado = sentencia.executeUpdate() > 0;
            if (!eliminado) {
                throw new PersistenciaException("No se pudo eliminar el torneo con código: " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el torneo " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existePorCodigo(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_EXISTE)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el torneo " + codigo + ": " + e.getMessage(), e);
        }
    }

    private void asignarCamposEspecificos(PreparedStatement sentencia, Torneo torneo, int indice) throws SQLException {
        Integer eloMinimo = null;
        String modalidadDesempate = null;
        Integer integrantesTitulares = null;
        String formatoLlave = null;
        Integer duracionMaximaMinutos = null;
        String servidorRegional = null;

        if (torneo instanceof TorneoIndividual individual) {
            eloMinimo = individual.getEloMinimo();
            modalidadDesempate = individual.getModalidadDesempate().name();
        } else if (torneo instanceof TorneoPorEquipos equipos) {
            integrantesTitulares = equipos.getIntegrantesTitulares();
            formatoLlave = equipos.getFormatoLlave().name();
        } else if (torneo instanceof TorneoRelampago relampago) {
            duracionMaximaMinutos = relampago.getDuracionMaximaMinutos();
            servidorRegional = relampago.getServidorRegional().name();
        } else {
            throw new SQLException("Tipo de torneo no soportado: " + torneo.getClass().getName());
        }

        asignarEntero(sentencia, indice, eloMinimo);
        asignarTexto(sentencia, indice + 1, modalidadDesempate);
        asignarEntero(sentencia, indice + 2, integrantesTitulares);
        asignarTexto(sentencia, indice + 3, formatoLlave);
        asignarEntero(sentencia, indice + 4, duracionMaximaMinutos);
        asignarTexto(sentencia, indice + 5, servidorRegional);
    }

    private void asignarEntero(PreparedStatement sentencia, int indice, Integer valor) throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setInt(indice, valor);
        }
    }

    private void asignarTexto(PreparedStatement sentencia, int indice, String valor) throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor);
        }
    }

    private Torneo mapearTorneo(ResultSet resultado) throws SQLException {
        try {
            Jugador jugador = new Jugador(
                    resultado.getString("jugador_rut"),
                    resultado.getString("jugador_nombre"),
                    resultado.getString("jugador_nickname"),
                    resultado.getString("jugador_telefono"));

            String tipo = resultado.getString("tipo_torneo");
            String codigo = resultado.getString("codigo");
            String nombre = resultado.getString("nombre");
            Videojuego videojuego = Videojuego.valueOf(resultado.getString("videojuego"));
            int anio = resultado.getInt("anio_realizacion");
            int rondas = resultado.getInt("cantidad_rondas");
            EstadoTorneo estado = EstadoTorneo.valueOf(resultado.getString("estado"));

            switch (tipo) {
                case TorneoDAO.TIPO_INDIVIDUAL:
                    return new TorneoIndividual(
                            codigo, nombre, videojuego, anio, rondas, estado, jugador,
                            resultado.getInt("elo_minimo"),
                            ModalidadDesempate.valueOf(resultado.getString("modalidad_desempate")));
                case TorneoDAO.TIPO_EQUIPOS:
                    return new TorneoPorEquipos(
                            codigo, nombre, videojuego, anio, rondas, estado, jugador,
                            resultado.getInt("integrantes_titulares"),
                            FormatoLlave.valueOf(resultado.getString("formato_llave")));
                case TorneoDAO.TIPO_RELAMPAGO:
                    return new TorneoRelampago(
                            codigo, nombre, videojuego, anio, rondas, estado, jugador,
                            resultado.getInt("duracion_maxima_minutos"),
                            ServidorRegional.valueOf(resultado.getString("servidor_regional")));
                default:
                    throw new SQLException("Tipo de torneo desconocido en la base de datos: " + tipo);
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new SQLException("Registro de torneo inconsistente en la base de datos: " + e.getMessage(), e);
        }
    }
}
