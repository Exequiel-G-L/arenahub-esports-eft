package cl.arenahub.controller;

import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.exception.ReglaNegocioException;
import cl.arenahub.exception.ValidacionException;
import cl.arenahub.model.Jugador;
import cl.arenahub.model.Torneo;
import cl.arenahub.model.TorneoPorEquipos;
import cl.arenahub.model.enums.EstadoTorneo;
import cl.arenahub.repository.JugadorRepository;
import cl.arenahub.repository.TorneoRepository;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {
    private static final Logger LOGGER = Logger.getLogger(MainController.class.getName());

    private final TorneoRepository torneoRepository;
    private final JugadorRepository jugadorRepository;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ObservableList<Torneo> torneosObservable = FXCollections.observableArrayList();
    private final FilteredList<Torneo> torneosFiltrados = new FilteredList<>(torneosObservable, torneo -> true);

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private TableView<Torneo> tblTorneos;
    @FXML
    private TableColumn<Torneo, String> colCodigo;
    @FXML
    private TableColumn<Torneo, String> colNombre;
    @FXML
    private TableColumn<Torneo, String> colTipo;
    @FXML
    private TableColumn<Torneo, String> colVideojuego;
    @FXML
    private TableColumn<Torneo, String> colJugador;
    @FXML
    private TableColumn<Torneo, EstadoTorneo> colEstado;
    @FXML
    private TableColumn<Torneo, Double> colCosto;
    @FXML
    private Label lblTotalTorneos;
    @FXML
    private Label lblRecaudacionTotal;
    @FXML
    private Label lblMensaje;
    @FXML
    private Button btnNuevo;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnAvanzarEstado;
    @FXML
    private Button btnNuevoJugador;

    public MainController(TorneoRepository torneoRepository, JugadorRepository jugadorRepository) {
        this.torneoRepository = torneoRepository;
        this.jugadorRepository = jugadorRepository;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarTabla();
        configurarBotones();
        cargarDatosIniciales();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getCodigo()));
        colNombre.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getNombre()));
        colTipo.setCellValueFactory(datos -> new SimpleStringProperty(TorneoRepository.etiquetaTipo(datos.getValue())));
        colVideojuego.setCellValueFactory(datos ->
                new SimpleStringProperty(datos.getValue().getVideojuego().toString()));
        colJugador.setCellValueFactory(datos -> new SimpleStringProperty(describirJugador(datos.getValue())));

        colEstado.setCellValueFactory(datos -> new SimpleObjectProperty<>(datos.getValue().getEstado()));
        colEstado.setCellFactory(columna -> new TableCell<Torneo, EstadoTorneo>() {
            @Override
            protected void updateItem(EstadoTorneo estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeIf(clase -> clase.startsWith("estado-"));
                if (vacio || estado == null) {
                    setText(null);
                } else {
                    setText(formatearEstado(estado));
                    getStyleClass().add(claseCssDeEstado(estado));
                }
            }
        });

        colCosto.setCellValueFactory(datos ->
                new SimpleObjectProperty<>(datos.getValue().calcularCostoInscripcion()));
        colCosto.setCellFactory(columna -> new TableCell<Torneo, Double>() {
            @Override
            protected void updateItem(Double costo, boolean vacio) {
                super.updateItem(costo, vacio);
                if (vacio || costo == null) {
                    setText(null);
                } else {
                    setText(formatearMonto(costo));
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                TorneoRepository.ETIQUETA_TODOS,
                TorneoRepository.ETIQUETA_INDIVIDUAL,
                TorneoRepository.ETIQUETA_EQUIPOS,
                TorneoRepository.ETIQUETA_RELAMPAGO));
        cmbFiltroTipo.setValue(TorneoRepository.ETIQUETA_TODOS);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((observable, anterior, nuevo) -> aplicarFiltro());

        torneosFiltrados.addListener((ListChangeListener<Torneo>) cambio -> actualizarIndicadores());
    }

    private void configurarTabla() {
        SortedList<Torneo> torneosOrdenados = new SortedList<>(torneosFiltrados);
        torneosOrdenados.comparatorProperty().bind(tblTorneos.comparatorProperty());
        tblTorneos.setItems(torneosOrdenados);
        tblTorneos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tblTorneos.setPlaceholder(new Label("No hay torneos que coincidan con la búsqueda."));

        tblTorneos.setRowFactory(tabla -> {
            TableRow<Torneo> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });
    }

    private void configurarBotones() {
        BooleanBinding sinSeleccion = tblTorneos.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnAvanzarEstado.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Torneo seleccionado = tblTorneos.getSelectionModel().getSelectedItem();
            return seleccionado == null || seleccionado.getEstado() == EstadoTorneo.FINALIZADO;
        }, tblTorneos.getSelectionModel().selectedItemProperty()));
    }

    private void cargarDatosIniciales() {
        try {
            jugadorRepository.cargar();
            torneoRepository.cargar();
            torneosObservable.setAll(torneoRepository.listar());
            lblMensaje.setText("Datos cargados desde MySQL.");
        } catch (PersistenciaException e) {
            LOGGER.log(Level.SEVERE, "No se pudieron cargar los datos iniciales", e);
            lblMensaje.setText("No se pudieron cargar los datos.");
            Platform.runLater(() -> FormularioTorneoController.mostrarAlerta(Alert.AlertType.ERROR,
                    "Error de conexión", "No fue posible cargar la información",
                    e.getMessage() + "\n\nQué revisar: que MySQL esté en ejecución, que exista la base "
                            + "arenahub_db (database/schema.sql) y que las credenciales de ConexionDB sean correctas.",
                    ventanaActual()));
        }
        actualizarIndicadores();
    }

    @FXML
    private void onNuevoTorneo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarTorneo() {
        Torneo seleccionado = obtenerSeleccion();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onEliminarTorneo() {
        Torneo seleccionado = obtenerSeleccion();
        if (seleccionado == null) {
            return;
        }

        ButtonType botonEliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType botonCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminará el torneo \"" + seleccionado.getNombre() + "\" (" + seleccionado.getCodigo()
                        + ") de forma permanente. Esta acción no se puede deshacer.",
                botonEliminar, botonCancelar);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar el torneo " + seleccionado.getCodigo() + "?");
        FormularioTorneoController.aplicarEstilos(confirmacion.getDialogPane());
        Window propietario = ventanaActual();
        if (propietario != null) {
            confirmacion.initOwner(propietario);
        }

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == botonEliminar) {
            try {
                torneoRepository.eliminar(seleccionado.getCodigo());
                recargarTabla(null);
                lblMensaje.setText("Torneo " + seleccionado.getCodigo() + " eliminado.");
            } catch (PersistenciaException | ReglaNegocioException e) {
                FormularioTorneoController.mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar",
                        "El torneo no fue eliminado", e.getMessage(), ventanaActual());
            }
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Torneo seleccionado = obtenerSeleccion();
        if (seleccionado == null) {
            return;
        }
        try {
            EstadoTorneo nuevoEstado = torneoRepository.avanzarEstado(seleccionado.getCodigo());
            recargarTabla(seleccionado.getCodigo());
            lblMensaje.setText("El torneo " + seleccionado.getCodigo() + " avanzó a "
                    + formatearEstado(nuevoEstado) + ".");
        } catch (PersistenciaException | ReglaNegocioException e) {
            FormularioTorneoController.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo avanzar el estado",
                    "El estado del torneo no cambió", e.getMessage(), ventanaActual());
        }
    }

    @FXML
    private void onNuevoJugador() {
        Optional<Jugador> registrado =
                FormularioTorneoController.solicitarNuevoJugador(ventanaActual(), jugadorRepository);
        registrado.ifPresent(jugador -> lblMensaje.setText("Jugador registrado: "
                + jugador.getNickname() + " (" + jugador.getRut() + ")."));
    }

    private void abrirFormulario(Torneo torneoAEditar) {
        try {
            URL vista = getClass().getResource("/view/FormularioTorneoView.fxml");
            URL estilos = getClass().getResource("/css/styles.css");
            if (vista == null || estilos == null) {
                throw new IOException("No se encontraron los recursos del formulario.");
            }

            FXMLLoader cargador = new FXMLLoader(vista);
            Parent raiz = cargador.load();
            FormularioTorneoController controlador = cargador.getController();
            controlador.inicializar(torneoRepository, jugadorRepository, torneoAEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            Window propietario = ventanaActual();
            if (propietario != null) {
                ventana.initOwner(propietario);
            }
            ventana.setTitle(torneoAEditar == null ? "Nuevo torneo" : "Editar torneo " + torneoAEditar.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(estilos.toExternalForm());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                recargarTabla(controlador.getCodigoGuardado());
                lblMensaje.setText(torneoAEditar == null
                        ? "Torneo " + controlador.getCodigoGuardado() + " creado correctamente."
                        : "Torneo " + controlador.getCodigoGuardado() + " actualizado correctamente.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "No se pudo abrir el formulario de torneo", e);
            FormularioTorneoController.mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario", e.getMessage(), ventanaActual());
        } catch (ValidacionException | ReglaNegocioException e) {
            FormularioTorneoController.mostrarAlerta(Alert.AlertType.WARNING, "No se pudo abrir el formulario",
                    "Revise los datos del torneo", e.getMessage(), ventanaActual());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String claveTipo = TorneoRepository.claveTipoDesdeEtiqueta(cmbFiltroTipo.getValue());
        torneosFiltrados.setPredicate(torneo -> torneoRepository.coincide(torneo, texto, claveTipo));
    }

    private void recargarTabla(String codigoASeleccionar) {
        torneosObservable.setAll(torneoRepository.listar());
        actualizarIndicadores();
        if (codigoASeleccionar != null) {
            torneosObservable.stream()
                    .filter(torneo -> torneo.getCodigo().equals(codigoASeleccionar))
                    .findFirst()
                    .ifPresent(torneo -> {
                        tblTorneos.getSelectionModel().select(torneo);
                        tblTorneos.scrollTo(torneo);
                    });
        }
    }

    private void actualizarIndicadores() {
        lblTotalTorneos.setText(String.valueOf(torneosFiltrados.size()));
        lblRecaudacionTotal.setText(formatearMonto(torneoRepository.calcularRecaudacion(torneosFiltrados)));
    }

    private Torneo obtenerSeleccion() {
        Torneo seleccionado = tblTorneos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            FormularioTorneoController.mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección",
                    "Seleccione un torneo", "Elija una fila de la tabla antes de realizar esta acción.",
                    ventanaActual());
        }
        return seleccionado;
    }

    private String describirJugador(Torneo torneo) {
        Jugador jugador = torneo.getJugador();
        String texto = jugador.getNombreCompleto() + " [" + jugador.getNickname() + "]";
        if (torneo instanceof TorneoPorEquipos) {
            texto = texto + " (Capitán)";
        }
        return texto;
    }

    private String formatearEstado(EstadoTorneo estado) {
        return switch (estado) {
            case PROGRAMADO -> "Programado";
            case EN_INSCRIPCION -> "En inscripción";
            case EN_CURSO -> "En curso";
            case FINALIZADO -> "Finalizado";
        };
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private String claseCssDeEstado(EstadoTorneo estado) {
        return "estado-" + estado.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    private Window ventanaActual() {
        if (tblTorneos != null && tblTorneos.getScene() != null) {
            return tblTorneos.getScene().getWindow();
        }
        return null;
    }
}
