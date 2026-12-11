package cl.arenahub.repository;

import cl.arenahub.dao.JugadorDAO;
import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.exception.ReglaNegocioException;
import cl.arenahub.exception.ValidacionException;
import cl.arenahub.model.Jugador;
import cl.arenahub.util.ValidadorUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JugadorRepository {

    private final JugadorDAO jugadorDAO;
    private final List<Jugador> jugadores = new ArrayList<>();

    public JugadorRepository(JugadorDAO jugadorDAO) {
        this.jugadorDAO = Objects.requireNonNull(jugadorDAO, "El JugadorDAO no puede ser nulo");
    }

    public void cargar() throws PersistenciaException {
        List<Jugador> desdeBaseDeDatos = jugadorDAO.obtenerTodos();
        jugadores.clear();
        jugadores.addAll(desdeBaseDeDatos);
    }

    public List<Jugador> listar() {
        return Collections.unmodifiableList(new ArrayList<>(jugadores));
    }

    public Optional<Jugador> buscarPorRut(String rut) {
        if (rut == null) {
            return Optional.empty();
        }
        String rutBuscado = ValidadorUtil.normalizarRut(rut.trim());
        return jugadores.stream()
                .filter(jugador -> jugador.getRut().equalsIgnoreCase(rutBuscado))
                .findFirst();
    }

    public void registrar(Jugador jugador) throws PersistenciaException {
        validar(jugador);
        if (buscarPorRut(jugador.getRut()).isPresent() || jugadorDAO.existePorRut(jugador.getRut())) {
            throw new ReglaNegocioException("Ya existe un jugador registrado con el RUT " + jugador.getRut() + ".");
        }
        jugadorDAO.insertar(jugador);
        jugadores.add(jugador);
    }

    public void actualizar(Jugador jugador) throws PersistenciaException {
        validar(jugador);
        int posicion = posicionDe(jugador.getRut());
        if (posicion < 0) {
            throw new ReglaNegocioException("No existe un jugador con el RUT " + jugador.getRut() + ".");
        }
        jugadorDAO.actualizar(jugador);
        jugadores.set(posicion, jugador);
    }

    public void eliminar(String rut) throws PersistenciaException {
        int posicion = posicionDe(rut);
        if (posicion < 0) {
            throw new ReglaNegocioException("No existe un jugador con el RUT " + rut + ".");
        }
        String rutExistente = jugadores.get(posicion).getRut();
        int torneosAsociados = jugadorDAO.contarTorneosAsociados(rutExistente);
        if (torneosAsociados > 0) {
            throw new ReglaNegocioException("No se puede eliminar al jugador " + rutExistente + " porque tiene "
                    + torneosAsociados + " torneo(s) asociado(s). Elimine o reasigne esos torneos primero.");
        }
        jugadorDAO.eliminar(rutExistente);
        jugadores.remove(posicion);
    }

    private void validar(Jugador jugador) {
        if (jugador == null) {
            throw new ValidacionException("El jugador no puede ser nulo.");
        }
        ValidadorUtil.validarRut(jugador.getRut());
        if (jugador.getNombreCompleto() == null || jugador.getNombreCompleto().isBlank()) {
            throw new ValidacionException("El nombre completo del jugador es obligatorio.");
        }
        if (jugador.getNickname() == null || jugador.getNickname().isBlank()) {
            throw new ValidacionException("El nickname del jugador es obligatorio.");
        }
        ValidadorUtil.validarTelefono(jugador.getTelefono());
    }

    private int posicionDe(String rut) {
        if (rut == null) {
            return -1;
        }
        String rutBuscado = ValidadorUtil.normalizarRut(rut.trim());
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).getRut().equalsIgnoreCase(rutBuscado)) {
                return i;
            }
        }
        return -1;
    }
}
