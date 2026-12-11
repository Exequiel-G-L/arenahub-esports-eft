package cl.arenahub.dao.impl;

import cl.arenahub.dao.JugadorDAO;
import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.model.Jugador;
import cl.arenahub.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JugadorDAOImpl implements JugadorDAO {

    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, nickname, telefono FROM jugadores ORDER BY nickname";
    private static final String SQL_BUSCAR_POR_RUT =
            "SELECT rut, nombre_completo, nickname, telefono FROM jugadores WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO jugadores (rut, nombre_completo, nickname, telefono) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE jugadores SET nombre_completo = ?, nickname = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM jugadores WHERE rut = ?";
    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM jugadores WHERE rut = ?";
    private static final String SQL_CONTAR_TORNEOS =
            "SELECT COUNT(*) FROM torneos WHERE rut_jugador = ?";

    @Override
    public List<Jugador> obtenerTodos() throws PersistenciaException {
        List<Jugador> jugadores = new ArrayList<>();
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                jugadores.add(mapearJugador(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los jugadores: " + e.getMessage(), e);
        }
        return jugadores;
    }

    @Override
    public Optional<Jugador> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_RUT)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearJugador(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar al jugador " + rut + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Jugador jugador) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            sentencia.setString(1, jugador.getRut());
            sentencia.setString(2, jugador.getNombreCompleto());
            sentencia.setString(3, jugador.getNickname());
            sentencia.setString(4, jugador.getTelefono());
            boolean guardado = sentencia.executeUpdate() > 0;
            if (!guardado) {
                throw new PersistenciaException("No se pudo registrar al jugador " + jugador.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar al jugador " + jugador.getRut()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Jugador jugador) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, jugador.getNombreCompleto());
            sentencia.setString(2, jugador.getNickname());
            sentencia.setString(3, jugador.getTelefono());
            sentencia.setString(4, jugador.getRut());
            boolean actualizado = sentencia.executeUpdate() > 0;
            if (!actualizado) {
                throw new PersistenciaException("No se encontró al jugador " + jugador.getRut() + " para actualizarlo.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar al jugador " + jugador.getRut()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setString(1, rut);
            boolean eliminado = sentencia.executeUpdate() > 0;
            if (!eliminado) {
                throw new PersistenciaException("No se pudo eliminar al jugador con RUT: " + rut);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar al jugador " + rut + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existePorRut(String rut) throws PersistenciaException {
        return contar(SQL_EXISTE, rut) > 0;
    }

    @Override
    public int contarTorneosAsociados(String rut) throws PersistenciaException {
        return contar(SQL_CONTAR_TORNEOS, rut);
    }

    private int contar(String sql, String rut) throws PersistenciaException {
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la información del jugador: " + e.getMessage(), e);
        }
    }

    private Jugador mapearJugador(ResultSet resultado) throws SQLException {
        try {
            return new Jugador(
                    resultado.getString("rut"),
                    resultado.getString("nombre_completo"),
                    resultado.getString("nickname"),
                    resultado.getString("telefono"));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Registro de jugador inconsistente en la base de datos: " + e.getMessage(), e);
        }
    }
}
