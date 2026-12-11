package cl.arenahub.repository;

import cl.arenahub.dao.TorneoDAO;
import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.exception.ReglaNegocioException;
import cl.arenahub.exception.ValidacionException;
import cl.arenahub.model.Jugador;
import cl.arenahub.model.Torneo;
import cl.arenahub.model.TorneoIndividual;
import cl.arenahub.model.TorneoPorEquipos;
import cl.arenahub.model.TorneoRelampago;
import cl.arenahub.model.enums.EstadoTorneo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class TorneoRepository {

    public static final int MAX_ACTIVOS_POR_JUGADOR = 3;
    public static final int MAX_RELAMPAGO_ACTIVOS = 4;
    public static final int MAX_EQUIPOS_ACTIVOS = 8;
    public static final int MAX_INDIVIDUAL_ACTIVOS = 12;

    public static final String ETIQUETA_TODOS = "Todos";
    public static final String ETIQUETA_INDIVIDUAL = TorneoIndividual.TIPO;
    public static final String ETIQUETA_EQUIPOS = TorneoPorEquipos.TIPO;
    public static final String ETIQUETA_RELAMPAGO = TorneoRelampago.TIPO;

    private final TorneoDAO torneoDAO;
    private final List<Torneo> torneos = new ArrayList<>();

    public TorneoRepository(TorneoDAO torneoDAO) {
        this.torneoDAO = Objects.requireNonNull(torneoDAO, "El TorneoDAO no puede ser nulo");
    }

    public void cargar() throws PersistenciaException {
        List<Torneo> desdeBaseDeDatos = torneoDAO.obtenerTodos();
        torneos.clear();
        torneos.addAll(desdeBaseDeDatos);
    }

    public List<Torneo> listar() {
        return Collections.unmodifiableList(new ArrayList<>(torneos));
    }

    public Optional<Torneo> buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        String codigoBuscado = codigo.trim();
        return torneos.stream()
                .filter(torneo -> torneo.getCodigo().equalsIgnoreCase(codigoBuscado))
                .findFirst();
    }

    public List<Torneo> buscarTorneo(String texto) {
        return buscarTorneo(texto, null);
    }

    public List<Torneo> buscarTorneo(String texto, String claveTipo) {
        return torneos.stream()
                .filter(torneo -> coincide(torneo, texto, claveTipo))
                .toList();
    }

    public List<Torneo> buscarTorneo(Jugador jugador) {
        if (jugador == null) {
            return List.of();
        }
        return torneos.stream()
                .filter(torneo -> torneo.getJugador().getRut().equalsIgnoreCase(jugador.getRut()))
                .toList();
    }

    public boolean coincide(Torneo torneo, String texto, String claveTipo) {
        if (claveTipo != null && !claveTipo.isBlank() && !TorneoDAO.tipoDe(torneo).equals(claveTipo)) {
            return false;
        }
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String criterio = normalizar(texto);
        Jugador jugador = torneo.getJugador();
        return normalizar(torneo.getCodigo()).contains(criterio)
                || normalizar(torneo.getNombre()).contains(criterio)
                || normalizar(jugador.getRut()).contains(criterio)
                || normalizar(jugador.getNombreCompleto()).contains(criterio)
                || normalizar(jugador.getNickname()).contains(criterio);
    }

    public void registrar(Torneo torneo) throws PersistenciaException {
        validarBasico(torneo);
        if (torneo.getEstado() != EstadoTorneo.PROGRAMADO) {
            throw new ValidacionException("Todo torneo nuevo debe iniciar en estado PROGRAMADO.");
        }
        if (buscarPorCodigo(torneo.getCodigo()).isPresent() || torneoDAO.existePorCodigo(torneo.getCodigo())) {
            throw new ReglaNegocioException("Ya existe un torneo con el código " + torneo.getCodigo() + ".");
        }
        verificarReglasDeNegocio(torneo, null);
        torneoDAO.insertar(torneo);
        torneos.add(torneo);
    }

    public void actualizar(String codigoOriginal, Torneo modificado) throws PersistenciaException {
        validarBasico(modificado);
        Torneo actual = obtenerExistente(codigoOriginal);

        if (!actual.getCodigo().equals(modificado.getCodigo())) {
            throw new ReglaNegocioException("El código de un torneo no puede modificarse una vez creado (original: "
                    + actual.getCodigo() + ", intentado: " + modificado.getCodigo() + ").");
        }
        if (!TorneoDAO.tipoDe(actual).equals(TorneoDAO.tipoDe(modificado))) {
            throw new ReglaNegocioException("El tipo de un torneo no puede cambiarse una vez creado.");
        }
        if (actual.getEstado() != modificado.getEstado()) {
            throw new ReglaNegocioException("El estado solo puede modificarse con la acción Avanzar Estado.");
        }

        verificarReglasDeNegocio(modificado, actual.getCodigo());
        torneoDAO.actualizar(modificado);
        torneos.set(posicionDe(actual.getCodigo()), modificado);
    }

    public EstadoTorneo avanzarEstado(String codigo) throws PersistenciaException {
        Torneo torneo = obtenerExistente(codigo);
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            throw new ReglaNegocioException("El torneo " + torneo.getCodigo()
                    + " ya está FINALIZADO y no admite más cambios de estado.");
        }
        EstadoTorneo siguiente = torneo.getEstado().siguiente();
        torneoDAO.actualizarEstado(torneo.getCodigo(), siguiente);
        torneo.setEstado(siguiente);
        return siguiente;
    }

    public void eliminar(String codigo) throws PersistenciaException {
        Torneo torneo = obtenerExistente(codigo);
        torneoDAO.eliminar(torneo.getCodigo());
        torneos.remove(posicionDe(torneo.getCodigo()));
    }

    public int contarActivosPorJugador(String rut) {
        return (int) torneos.stream()
                .filter(this::estaActivo)
                .filter(torneo -> torneo.getJugador().getRut().equalsIgnoreCase(rut))
                .count();
    }

    public int contarActivosPorTipo(String claveTipo) {
        return (int) torneos.stream()
                .filter(this::estaActivo)
                .filter(torneo -> TorneoDAO.tipoDe(torneo).equals(claveTipo))
                .count();
    }

    public double calcularRecaudacion(Collection<? extends Torneo> coleccion) {
        double total = 0;
        for (Torneo torneo : coleccion) {
            total += torneo.calcularCostoInscripcion();
        }
        return total;
    }

    public static String etiquetaTipo(Torneo torneo) {
        return torneo.getTipo();
    }

    public static String claveTipoDesdeEtiqueta(String etiqueta) {
        if (ETIQUETA_INDIVIDUAL.equals(etiqueta)) {
            return TorneoDAO.TIPO_INDIVIDUAL;
        }
        if (ETIQUETA_EQUIPOS.equals(etiqueta)) {
            return TorneoDAO.TIPO_EQUIPOS;
        }
        if (ETIQUETA_RELAMPAGO.equals(etiqueta)) {
            return TorneoDAO.TIPO_RELAMPAGO;
        }
        return null;
    }

    private void verificarReglasDeNegocio(Torneo torneo, String codigoExcluido) {
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            return;
        }

        String rut = torneo.getJugador().getRut();
        long activosDelJugador = torneos.stream()
                .filter(otro -> !otro.getCodigo().equals(codigoExcluido))
                .filter(this::estaActivo)
                .filter(otro -> otro.getJugador().getRut().equalsIgnoreCase(rut))
                .count();
        if (activosDelJugador >= MAX_ACTIVOS_POR_JUGADOR) {
            throw new ReglaNegocioException("R2: el jugador " + torneo.getJugador().getNickname()
                    + " ya tiene " + activosDelJugador + " torneos activos (máximo " + MAX_ACTIVOS_POR_JUGADOR
                    + "). Finalice uno de sus torneos o asigne otro jugador.");
        }

        String claveTipo = TorneoDAO.tipoDe(torneo);
        long activosDelTipo = torneos.stream()
                .filter(otro -> !otro.getCodigo().equals(codigoExcluido))
                .filter(this::estaActivo)
                .filter(otro -> TorneoDAO.tipoDe(otro).equals(claveTipo))
                .count();
        int limite = limitePorTipo(claveTipo);
        if (activosDelTipo >= limite) {
            throw new ReglaNegocioException("R3: ya existen " + activosDelTipo + " torneos " + torneo.getTipo()
                    + " no finalizados (máximo " + limite + "). Finalice uno antes de crear otro de este tipo.");
        }
    }

    private int limitePorTipo(String claveTipo) {
        return switch (claveTipo) {
            case TorneoDAO.TIPO_RELAMPAGO -> MAX_RELAMPAGO_ACTIVOS;
            case TorneoDAO.TIPO_EQUIPOS -> MAX_EQUIPOS_ACTIVOS;
            case TorneoDAO.TIPO_INDIVIDUAL -> MAX_INDIVIDUAL_ACTIVOS;
            default -> throw new ValidacionException("Tipo de torneo no soportado: " + claveTipo);
        };
    }

    private boolean estaActivo(Torneo torneo) {
        return torneo.getEstado() != EstadoTorneo.FINALIZADO;
    }

    private void validarBasico(Torneo torneo) {
        if (torneo == null) {
            throw new ValidacionException("El torneo no puede ser nulo.");
        }
        if (torneo.getCodigo() == null || torneo.getCodigo().isBlank()) {
            throw new ValidacionException("El código del torneo es obligatorio.");
        }
        if (torneo.getNombre() == null || torneo.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del torneo es obligatorio.");
        }
        if (torneo.getJugador() == null) {
            throw new ValidacionException("El torneo debe estar asociado a un jugador.");
        }
        if (torneo.getEstado() == null) {
            throw new ValidacionException("El estado del torneo es obligatorio.");
        }
    }

    private Torneo obtenerExistente(String codigo) {
        return buscarPorCodigo(codigo)
                .orElseThrow(() -> new ReglaNegocioException("No existe un torneo con el código " + codigo + "."));
    }

    private int posicionDe(String codigo) {
        for (int i = 0; i < torneos.size(); i++) {
            if (torneos.get(i).getCodigo().equals(codigo)) {
                return i;
            }
        }
        throw new ReglaNegocioException("El torneo " + codigo + " no está en la colección en memoria.");
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
    }
}
