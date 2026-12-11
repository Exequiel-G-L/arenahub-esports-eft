package cl.arenahub.controller;

import cl.arenahub.exception.PersistenciaException;
import cl.arenahub.exception.ReglaNegocioException;
import cl.arenahub.exception.ValidacionException;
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
import cl.arenahub.repository.JugadorRepository;
import cl.arenahub.repository.TorneoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.Locale;
import java.util.Optional;

public class FormularioTorneoController {
    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<String> cmbTipoTorneo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<Videojuego> cmbVideojuego;
    @FXML
    private Label lblCodigoAyuda;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtRondas;
    @FXML
    private ComboBox<Jugador> cmbJugador;
    @FXML
    private Button btnNuevoJugador;
    @FXML
    private Label lblEstadoActual;

    @FXML
    private VBox pnlIndividual;
    @FXML
    private TextField txtEloMinimo;
    @FXML
    private ComboBox<ModalidadDesempate> cmbModalidadDesempate;

    @FXML
    private VBox pnlEquipos;
    @FXML
    private TextField txtIntegrantes;
    @FXML
    private ComboBox<FormatoLlave> cmbFormatoLlave;

    @FXML
    private VBox pnlRelampago;
    @FXML
    private TextField txtDuracion;
    @FXML
    private ComboBox<ServidorRegional> cmbServidorRegional;

    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private TorneoRepository torneoRepository;
    private JugadorRepository jugadorRepository;
    private Torneo torneoOriginal;
    private boolean modoEdicion;
    private boolean guardado;
    private String codigoGuardado;

    @FXML
    private void initialize() {
        cmbTipoTorneo.setItems(FXCollections.observableArrayList(
                TorneoRepository.ETIQUETA_INDIVIDUAL,
                TorneoRepository.ETIQUETA_EQUIPOS,
                TorneoRepository.ETIQUETA_RELAMPAGO));
        cmbVideojuego.setItems(FXCollections.observableArrayList(Videojuego.values()));
        cmbModalidadDesempate.setItems(FXCollections.observableArrayList(ModalidadDesempate.values()));
        cmbFormatoLlave.setItems(FXCollections.observableArrayList(FormatoLlave.values()));
        cmbServidorRegional.setItems(FXCollections.observableArrayList(ServidorRegional.values()));

        cmbJugador.setConverter(new StringConverter<Jugador>() {
            @Override
            public String toString(Jugador jugador) {
                if (jugador == null) {
                    return "";
                }
                return jugador.getNickname() + " — " + jugador.getNombreCompleto() + " (" + jugador.getRut() + ")";
            }

            @Override
            public Jugador fromString(String texto) {
                return null;
            }
        });

        lblEstadoActual.setText(EstadoTorneo.PROGRAMADO.name());
        actualizarPaneles();
    }

    public void inicializar(TorneoRepository torneoRepository, JugadorRepository jugadorRepository,
                            Torneo torneoAEditar) {
        this.torneoRepository = torneoRepository;
        this.jugadorRepository = jugadorRepository;
        this.torneoOriginal = torneoAEditar;
        this.modoEdicion = torneoAEditar != null;

        cmbJugador.setItems(FXCollections.observableArrayList(jugadorRepository.listar()));

        if (modoEdicion) {
            cargarTorneo(torneoAEditar);
        } else {
            lblTitulo.setText("Nuevo torneo");
            lblEstadoActual.setText(EstadoTorneo.PROGRAMADO.name());
        }
    }

    private void cargarTorneo(Torneo torneo) {
        lblTitulo.setText("Editar torneo " + torneo.getCodigo());

        cmbTipoTorneo.setValue(TorneoRepository.etiquetaTipo(torneo));
        actualizarPaneles();

        txtCodigo.setText(torneo.getCodigo());
        txtNombre.setText(torneo.getNombre());
        cmbVideojuego.setValue(torneo.getVideojuego());
        txtAnio.setText(String.valueOf(torneo.getAnioRealizacion()));
        txtRondas.setText(String.valueOf(torneo.getCantidadRondas()));
        lblEstadoActual.setText(torneo.getEstado().name());
        seleccionarJugador(torneo.getJugador().getRut());

        if (torneo instanceof TorneoIndividual individual) {
            txtEloMinimo.setText(String.valueOf(individual.getEloMinimo()));
            cmbModalidadDesempate.setValue(individual.getModalidadDesempate());
        } else if (torneo instanceof TorneoPorEquipos equipos) {
            txtIntegrantes.setText(String.valueOf(equipos.getIntegrantesTitulares()));
            cmbFormatoLlave.setValue(equipos.getFormatoLlave());
        } else if (torneo instanceof TorneoRelampago relampago) {
            txtDuracion.setText(String.valueOf(relampago.getDuracionMaximaMinutos()));
            cmbServidorRegional.setValue(relampago.getServidorRegional());
        }

        txtCodigo.setDisable(true);
        cmbTipoTorneo.setDisable(true);
    }

    @FXML
    private void onTipoSeleccionado() {
        actualizarPaneles();
    }

    @FXML
    private void onNuevoJugador() {
        Optional<Jugador> nuevo = solicitarNuevoJugador(ventana(), jugadorRepository);
        nuevo.ifPresent(jugador -> {
            cmbJugador.setItems(FXCollections.observableArrayList(jugadorRepository.listar()));
            seleccionarJugador(jugador.getRut());
        });
    }

    @FXML
    private void onGuardar() {
        try {
            Torneo torneo = construirTorneo();
            if (modoEdicion) {
                torneoRepository.actualizar(torneoOriginal.getCodigo(), torneo);
            } else {
                torneoRepository.registrar(torneo);
            }
            guardado = true;
            codigoGuardado = torneo.getCodigo();
            cerrar();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Hay un dato que debe corregir",
                    e.getMessage() + "\n\nQué corregir: revise el campo indicado y ajústelo al formato o rango "
                            + "permitido (los rangos aparecen junto a cada campo).", ventana());
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Regla de negocio", "No se pudo guardar el torneo",
                    e.getMessage() + "\n\nQué corregir: ajuste los datos según la regla indicada, por ejemplo "
                            + "finalizando un torneo activo, usando otro jugador o eligiendo otro código.",
                    ventana());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getCodigoGuardado() {
        return codigoGuardado;
    }

    private Torneo construirTorneo() {
        String tipo = cmbTipoTorneo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de torneo.");
        }

        String codigo = modoEdicion
                ? torneoOriginal.getCodigo()
                : textoObligatorio(txtCodigo, "Código").toUpperCase(Locale.ROOT);
        String nombre = textoObligatorio(txtNombre, "Nombre");
        Videojuego videojuego = requerido(cmbVideojuego.getValue(), "Videojuego");
        int anio = parsearEntero(txtAnio.getText(), "Año de realización");
        int rondas = parsearEntero(txtRondas.getText(), "Cantidad de rondas");
        Jugador jugador = requerido(cmbJugador.getValue(),
                TorneoRepository.ETIQUETA_EQUIPOS.equals(tipo) ? "Jugador (capitán)" : "Jugador");
        EstadoTorneo estado = modoEdicion ? torneoOriginal.getEstado() : EstadoTorneo.PROGRAMADO;

        return switch (tipo) {
            case TorneoRepository.ETIQUETA_INDIVIDUAL -> new TorneoIndividual(
                    codigo, nombre, videojuego, anio, rondas, estado, jugador,
                    parsearEntero(txtEloMinimo.getText(), "ELO mínimo"),
                    requerido(cmbModalidadDesempate.getValue(), "Modalidad de desempate"));
            case TorneoRepository.ETIQUETA_EQUIPOS -> new TorneoPorEquipos(
                    codigo, nombre, videojuego, anio, rondas, estado, jugador,
                    parsearEntero(txtIntegrantes.getText(), "Integrantes titulares"),
                    requerido(cmbFormatoLlave.getValue(), "Formato de llave"));
            case TorneoRepository.ETIQUETA_RELAMPAGO -> new TorneoRelampago(
                    codigo, nombre, videojuego, anio, rondas, estado, jugador,
                    parsearEntero(txtDuracion.getText(), "Duración máxima (minutos)"),
                    requerido(cmbServidorRegional.getValue(), "Servidor regional"));
            default -> throw new ValidacionException("Tipo de torneo no soportado: " + tipo);
        };
    }

    private String textoObligatorio(TextField campo, String nombreCampo) {
        String texto = campo.getText();
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        return texto.trim();
    }

    private <T> T requerido(T valor, String nombreCampo) {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar un valor para \"" + nombreCampo + "\".");
        }
        return valor;
    }

    private int parsearEntero(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + nombreCampo
                    + "\" debe ser un número entero, sin letras ni decimales.", e);
        }
    }

    private void actualizarPaneles() {
        String tipo = cmbTipoTorneo.getValue();
        boolean esIndividual = TorneoRepository.ETIQUETA_INDIVIDUAL.equals(tipo);
        boolean esEquipos = TorneoRepository.ETIQUETA_EQUIPOS.equals(tipo);
        boolean esRelampago = TorneoRepository.ETIQUETA_RELAMPAGO.equals(tipo);

        mostrarPanel(pnlIndividual, esIndividual);
        mostrarPanel(pnlEquipos, esEquipos);
        mostrarPanel(pnlRelampago, esRelampago);

        if (esIndividual || esEquipos) {
            lblCodigoAyuda.setText("Formato: 3 letras mayúsculas + 3 números (ej: "
                    + (esIndividual ? "VAL101" : "LOL204") + ").");
        } else if (esRelampago) {
            lblCodigoAyuda.setText("Formato: 2 letras mayúsculas + 4 números (ej: RL2026).");
        } else {
            lblCodigoAyuda.setText("Seleccione un tipo para ver el formato del código.");
        }

        Window ventana = ventana();
        if (ventana != null) {
            ventana.sizeToScene();
        }
    }

    private void mostrarPanel(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
        panel.setDisable(!visible);
    }

    private void seleccionarJugador(String rut) {
        for (Jugador jugador : cmbJugador.getItems()) {
            if (jugador.getRut().equalsIgnoreCase(rut)) {
                cmbJugador.setValue(jugador);
                return;
            }
        }
    }

    private Window ventana() {
        if (btnGuardar != null && btnGuardar.getScene() != null) {
            return btnGuardar.getScene().getWindow();
        }
        return null;
    }

    private void cerrar() {
        Window ventana = ventana();
        if (ventana instanceof Stage escenario) {
            escenario.close();
        }
    }

    public static Optional<Jugador> solicitarNuevoJugador(Window propietario, JugadorRepository repositorio) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo jugador");
        dialogo.setHeaderText("Registre un jugador para asociarlo a torneos");
        if (propietario != null) {
            dialogo.initOwner(propietario);
        }

        ButtonType tipoRegistrar = new ButtonType("Registrar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(tipoRegistrar, ButtonType.CANCEL);

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-5");
        TextField txtNombreCompleto = new TextField();
        txtNombreCompleto.setPromptText("Nombre y apellidos");
        TextField txtNickname = new TextField();
        txtNickname.setPromptText("Nickname");
        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("9 dígitos, ej: 912345678");

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(10);
        formulario.setPadding(new Insets(16, 10, 6, 10));
        formulario.add(new Label("RUT *"), 0, 0);
        formulario.add(txtRut, 1, 0);
        formulario.add(new Label("Nombre completo *"), 0, 1);
        formulario.add(txtNombreCompleto, 1, 1);
        formulario.add(new Label("Nickname *"), 0, 2);
        formulario.add(txtNickname, 1, 2);
        formulario.add(new Label("Teléfono *"), 0, 3);
        formulario.add(txtTelefono, 1, 3);
        dialogo.getDialogPane().setContent(formulario);
        aplicarEstilos(dialogo.getDialogPane());

        Jugador[] registrado = new Jugador[1];
        Button botonRegistrar = (Button) dialogo.getDialogPane().lookupButton(tipoRegistrar);
        botonRegistrar.addEventFilter(ActionEvent.ACTION, evento -> {
            Window ventanaDialogo = dialogo.getDialogPane().getScene().getWindow();
            try {
                Jugador nuevo = new Jugador(
                        txtRut.getText().trim(),
                        txtNombreCompleto.getText().trim(),
                        txtNickname.getText().trim(),
                        txtTelefono.getText().trim());
                repositorio.registrar(nuevo);
                registrado[0] = nuevo;
            } catch (ValidacionException e) {
                evento.consume();
                mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Hay un dato que debe corregir",
                        e.getMessage() + "\n\nQué corregir: el RUT debe ser chileno válido (con guion y dígito "
                                + "verificador), el nombre y el nickname son obligatorios y el teléfono debe "
                                + "tener exactamente 9 dígitos numéricos.", ventanaDialogo);
            } catch (ReglaNegocioException | PersistenciaException e) {
                evento.consume();
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo registrar", "El jugador no fue registrado",
                        e.getMessage(), ventanaDialogo);
            }
        });

        dialogo.showAndWait();
        return Optional.ofNullable(registrado[0]);
    }

    public static void mostrarAlerta(Alert.AlertType tipo, String titulo, String encabezado, String mensaje,
                                     Window propietario) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.getDialogPane().setMinWidth(440);
        aplicarEstilos(alerta.getDialogPane());
        if (propietario != null) {
            alerta.initOwner(propietario);
        }
        alerta.showAndWait();
    }

    public static void aplicarEstilos(DialogPane panel) {
        URL estilos = FormularioTorneoController.class.getResource("/css/styles.css");
        if (estilos != null) {
            panel.getStylesheets().add(estilos.toExternalForm());
        }
    }
}
