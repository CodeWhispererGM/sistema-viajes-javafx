package sistemaviajes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Sistemaviajes extends Application {

    private static final BigDecimal LIMITE_KM = new BigDecimal("100.00");

    private final viajeservice servicio = new viajeservice();
    private final List<CheckBox> checksColaboradores = new ArrayList<>();
    private final List<colaborador> colaboradoresCargados = new ArrayList<>();
    private final ObservableList<viajeregistro> datosHistorialHoy = FXCollections.observableArrayList();

    private final String usuarioActivo = obtenerUsuarioSistema();

    private ComboBox<sucursal> cmbSucursal;
    private ComboBox<transportista> cmbTransportista;
    private VBox boxColaboradores;
    private ScrollPane scrollColaboradores;
    private Label lblDisponibilidad;
    private Label lblKm;
    private ProgressBar barraKm;
    private Label lblTotalEstimado;
    private Label lblGuiaBoton;
    private Button btnRegistrar;
    private Button btnAutoSeleccionar;
    private VBox cardComprobante;
    private Label lblEstadoTitulo;
    private GridPane gridComprobante;
    private Label lblComprobanteDetalle;

    private TableView<viajeregistro> tablaHistorial;
    private Label lblResumenDia;

    private static String obtenerUsuarioSistema() {
        String user = System.getProperty("user.name");
        return (user != null && !user.trim().isEmpty()) ? user.trim() : "usuario_prueba";
    }

    @Override
    public void start(Stage primaryStage) {
        Label lblTitulo = new Label("Sistema de Gestión y Registro de Viajes");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1a2b3c;");

        String fechaHoyTxt = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Label lblSubtitulo = new Label("Operación diaria (" + fechaHoyTxt + ") • Máx. 100.00 km por viaje • 1 viaje activo por colaborador/día");
        lblSubtitulo.setStyle("-fx-text-fill: #5c6b7a; -fx-font-size: 11.5px;");

        boolean bdOk = servicio.verificarConexion();
        Label lblConexionEstado = new Label(bdOk ? "● Base de datos conectada" : "● Sin conexión a MySQL");
        lblConexionEstado.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px; -fx-text-fill: " + (bdOk ? "#1b6e38;" : "#b71c1c;"));

        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10, lblSubtitulo, spacerTop, lblConexionEstado);
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        Tab tabRegistro = new Tab("Nuevo Registro");
        tabRegistro.setClosable(false);
        tabRegistro.setContent(construirPanelRegistro());

        Tab tabHistorial = new Tab("Viajes de Hoy / Auditoría");
        tabHistorial.setClosable(false);
        tabHistorial.setContent(construirPanelHistorial());

        TabPane tabPane = new TabPane(tabRegistro, tabHistorial);
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == tabHistorial) {
                cargarHistorialHoy();
            }
        });

        VBox root = new VBox(6, lblTitulo, barraSuperior, tabPane);
        root.setPadding(new Insets(12, 14, 12, 14));
        root.setStyle("-fx-background-color: #ffffff;");

        cargarHistorialHoy();
        actualizarResumenEnVivo();

        Scene scene = new Scene(root, 820, 800);
        primaryStage.setTitle("Sistema de Viajes - Registro y Control");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox construirPanelRegistro() {
        // Paso 1: Sucursal
        Label lblSucursal = new Label("1. Seleccione una sucursal");
        lblSucursal.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2b3c;");

        cmbSucursal = new ComboBox<>();
        cmbSucursal.setPromptText("Elija una sucursal...");
        cmbSucursal.setMaxWidth(Double.MAX_VALUE);
        cmbSucursal.setStyle("-fx-font-size: 12.5px; -fx-padding: 3;");
        cmbSucursal.getItems().addAll(servicio.listarSucursales());

        // Paso 2: Colaboradores + botón rápido
        Label lblColaboradores = new Label("2. Seleccione colaboradores");
        lblColaboradores.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2b3c;");

        lblDisponibilidad = new Label("Sin sucursal seleccionada");
        lblDisponibilidad.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c7a89;");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        btnAutoSeleccionar = new Button("Ajustar hasta 100.00 km");
        btnAutoSeleccionar.setStyle("-fx-font-size: 11px; -fx-padding: 3 10; -fx-background-color: #e9eff5; -fx-text-fill: #1f4e78; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        btnAutoSeleccionar.setDisable(true);

        HBox headerColab = new HBox(8, lblColaboradores, lblDisponibilidad, espaciador, btnAutoSeleccionar);
        headerColab.setAlignment(Pos.CENTER_LEFT);

        boxColaboradores = new VBox(5);
        boxColaboradores.setPadding(new Insets(6, 8, 6, 8));
        boxColaboradores.getChildren().add(new Label("Primero seleccione una sucursal para ver los colaboradores."));

        scrollColaboradores = new ScrollPane(boxColaboradores);
        scrollColaboradores.setFitToWidth(true);
        scrollColaboradores.setMinHeight(100);
        scrollColaboradores.setPrefHeight(105);
        scrollColaboradores.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #d6dee6; -fx-border-radius: 6; -fx-background-radius: 6;");

        // Métricas en vivo + barra de límite de 100 km
        lblKm = new Label("Kilómetros seleccionados: 0.00 km / 100.00 km");
        lblKm.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f4e78;");

        barraKm = new ProgressBar(0.0);
        barraKm.setMaxWidth(Double.MAX_VALUE);
        barraKm.setPrefHeight(9);
        barraKm.setStyle("-fx-accent: #1f4e78;");

        lblTotalEstimado = new Label("Total estimado a pagar: L 0.00");
        lblTotalEstimado.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #1b6e38;");

        VBox panelMetricas = new VBox(4, lblKm, barraKm, lblTotalEstimado);
        panelMetricas.setPadding(new Insets(8, 10, 8, 10));
        panelMetricas.setStyle("-fx-background-color: #f3f7fb; -fx-border-color: #d0dfed; -fx-border-radius: 6; -fx-background-radius: 6;");

        // Paso 3: Transportista
        Label lblTransportista = new Label("3. Seleccione un transportista");
        lblTransportista.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2b3c;");

        cmbTransportista = new ComboBox<>();
        cmbTransportista.setPromptText("Elija un transportista...");
        cmbTransportista.setMaxWidth(Double.MAX_VALUE);
        cmbTransportista.setStyle("-fx-font-size: 12.5px; -fx-padding: 3;");
        cmbTransportista.getItems().addAll(servicio.listarTransportistas());

        // Botones de acción centrados + guía de validación centrada
        btnRegistrar = new Button("Registrar Viaje");
        btnRegistrar.setStyle("-fx-background-color: #1f4e78; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-padding: 7 18; -fx-background-radius: 6; -fx-cursor: hand;");
        btnRegistrar.setDisable(true);

        Button btnLimpiar = new Button("Limpiar selección");
        btnLimpiar.setStyle("-fx-background-color: #eef1f4; -fx-text-fill: #2c3e50; -fx-font-size: 12.5px; -fx-padding: 7 15; -fx-background-radius: 6; -fx-cursor: hand;");

        HBox botonesBox = new HBox(12, btnRegistrar, btnLimpiar);
        botonesBox.setAlignment(Pos.CENTER);

        lblGuiaBoton = new Label("Seleccione sucursal, colaboradores y transportista.");
        lblGuiaBoton.setAlignment(Pos.CENTER);
        lblGuiaBoton.setMaxWidth(Double.MAX_VALUE);
        lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c7a89;");

        VBox bloqueAcciones = new VBox(3, botonesBox, lblGuiaBoton);
        bloqueAcciones.setAlignment(Pos.CENTER);

        // Tarjeta de Estado / Comprobante compacta y centrada en cuadrícula
        Label lblSeccionComprobante = new Label("Estado / Comprobante");
        lblSeccionComprobante.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2b3c;");
        lblSeccionComprobante.setAlignment(Pos.CENTER);
        lblSeccionComprobante.setMaxWidth(Double.MAX_VALUE);

        lblEstadoTitulo = new Label("Listo para registrar");
        lblEstadoTitulo.setAlignment(Pos.CENTER);
        lblEstadoTitulo.setMaxWidth(Double.MAX_VALUE);
        lblEstadoTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #34495e;");

        lblComprobanteDetalle = new Label("Complete los 3 pasos y presione \"Registrar Viaje\" para generar el comprobante.");
        lblComprobanteDetalle.setWrapText(true);
        lblComprobanteDetalle.setAlignment(Pos.CENTER);
        lblComprobanteDetalle.setMaxWidth(Double.MAX_VALUE);
        lblComprobanteDetalle.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #4f5d6b;");

        // Cuadrícula compacta de 4 columnas: [Etiqueta Izq] [Valor Izq] [Etiqueta Der] [Valor Der]
        gridComprobante = new GridPane();
        gridComprobante.setHgap(10);
        gridComprobante.setVgap(4);
        gridComprobante.setAlignment(Pos.CENTER);

        ColumnConstraints c1 = new ColumnConstraints(92);
        c1.setHalignment(HPos.RIGHT);
        ColumnConstraints c2 = new ColumnConstraints(215);
        c2.setHalignment(HPos.LEFT);
        ColumnConstraints c3 = new ColumnConstraints(96);
        c3.setHalignment(HPos.RIGHT);
        ColumnConstraints c4 = new ColumnConstraints(195);
        c4.setHalignment(HPos.LEFT);
        gridComprobante.getColumnConstraints().addAll(c1, c2, c3, c4);
        gridComprobante.setVisible(false);
        gridComprobante.setManaged(false);

        cardComprobante = new VBox(5, lblEstadoTitulo, lblComprobanteDetalle, gridComprobante);
        cardComprobante.setAlignment(Pos.CENTER);
        cardComprobante.setPadding(new Insets(9, 12, 9, 12));
        cardComprobante.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #ced6de; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");

        cmbSucursal.setOnAction(e -> cargarColaboradoresDeSucursal());
        cmbTransportista.setOnAction(e -> actualizarResumenEnVivo());
        btnAutoSeleccionar.setOnAction(e -> seleccionarHastaLimite());
        btnLimpiar.setOnAction(e -> limpiarSeleccion());
        btnRegistrar.setOnAction(e -> manejarRegistroViaje());

        VBox contenedor = new VBox(6);
        contenedor.setPadding(new Insets(8, 4, 4, 4));
        contenedor.getChildren().addAll(
                lblSucursal,
                cmbSucursal,
                headerColab,
                scrollColaboradores,
                panelMetricas,
                lblTransportista,
                cmbTransportista,
                bloqueAcciones,
                new Separator(),
                lblSeccionComprobante,
                cardComprobante
        );
        return contenedor;
    }

    private VBox construirPanelHistorial() {
        Label lblTituloHist = new Label("Viajes registrados hoy (" + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
        lblTituloHist.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1a2b3c;");

        Button btnRefrescar = new Button("Actualizar lista");
        btnRefrescar.setStyle("-fx-background-color: #e9eff5; -fx-text-fill: #1f4e78; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 5; -fx-cursor: hand;");
        btnRefrescar.setOnAction(e -> cargarHistorialHoy());

        Button btnAnular = new Button("Anular viaje seleccionado");
        btnAnular.setStyle("-fx-background-color: #fdecec; -fx-text-fill: #b71c1c; -fx-border-color: #e57373; -fx-border-radius: 5; -fx-background-radius: 5; -fx-font-weight: bold; -fx-padding: 6 12; -fx-cursor: hand;");
        btnAnular.setOnAction(e -> manejarAnulacionViaje());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox barraAcciones = new HBox(10, lblTituloHist, spacer, btnRefrescar, btnAnular);
        barraAcciones.setAlignment(Pos.CENTER_LEFT);

        tablaHistorial = new TableView<>(datosHistorialHoy);
        tablaHistorial.setPrefHeight(450);
        tablaHistorial.setPlaceholder(new Label("No hay viajes registrados en la fecha de hoy."));

        TableColumn<viajeregistro, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getId()));
        colId.setPrefWidth(55);

        TableColumn<viajeregistro, String> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraRegistro()));
        colHora.setPrefWidth(85);

        TableColumn<viajeregistro, String> colSuc = new TableColumn<>("Sucursal");
        colSuc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSucursal()));
        colSuc.setPrefWidth(155);

        TableColumn<viajeregistro, String> colTrans = new TableColumn<>("Transportista");
        colTrans.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransportista()));
        colTrans.setPrefWidth(135);

        TableColumn<viajeregistro, String> colColab = new TableColumn<>("Pers.");
        colColab.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidadColaboradores())));
        colColab.setPrefWidth(55);

        TableColumn<viajeregistro, String> colKm = new TableColumn<>("Total Km");
        colKm.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKmFormateado()));
        colKm.setPrefWidth(95);

        TableColumn<viajeregistro, String> colTotal = new TableColumn<>("Total Pagar");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTotalFormateado()));
        colTotal.setPrefWidth(105);

        TableColumn<viajeregistro, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colEstado.setPrefWidth(95);
        colEstado.setCellFactory(col -> new TableCell<viajeregistro, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("ANULADO".equalsIgnoreCase(item)) {
                        setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #1b6e38; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tablaHistorial.getColumns().addAll(colId, colHora, colSuc, colTrans, colColab, colKm, colTotal, colEstado);

        lblResumenDia = new Label("Cierre parcial del día (viajes activos): 0 viaje(s)   •   Distancia total: 0.00 km   •   Monto total: L 0.00");
        lblResumenDia.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1f4e78; -fx-padding: 8; -fx-background-color: #f3f7fb; -fx-border-color: #d0dfed; -fx-border-radius: 6; -fx-background-radius: 6;");
        lblResumenDia.setMaxWidth(Double.MAX_VALUE);

        Label lblNotaAuditoria = new Label("Nota de auditoría: Al anular un viaje con motivo, el registro permanece visible en el historial como ANULADO y los colaboradores quedan habilitados para un nuevo traslado.");
        lblNotaAuditoria.setWrapText(true);
        lblNotaAuditoria.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5c6b7a;");

        VBox panel = new VBox(10, barraAcciones, tablaHistorial, lblResumenDia, lblNotaAuditoria);
        panel.setPadding(new Insets(12, 4, 6, 4));
        return panel;
    }

    private void cargarHistorialHoy() {
        List<viajeregistro> lista = servicio.listarViajesHoy();
        datosHistorialHoy.setAll(lista);

        int viajesActivos = 0;
        BigDecimal sumaKmActivos = BigDecimal.ZERO;
        BigDecimal sumaMontoActivo = BigDecimal.ZERO;

        for (viajeregistro v : lista) {
            if ("ACTIVO".equalsIgnoreCase(v.getEstado())) {
                viajesActivos++;
                sumaKmActivos = sumaKmActivos.add(v.getTotalKm());
                sumaMontoActivo = sumaMontoActivo.add(v.getTotalPagar());
            }
        }

        lblResumenDia.setText(String.format(
                "Cierre parcial del día (viajes activos): %d viaje(s)   •   Distancia total: %s km   •   Monto total: L %s",
                viajesActivos,
                sumaKmActivos.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                sumaMontoActivo.setScale(2, RoundingMode.HALF_UP).toPlainString()
        ));
    }

    private void manejarAnulacionViaje() {
        viajeregistro seleccionado = tablaHistorial.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione un viaje", "Haga clic en un viaje de la tabla antes de anular.");
            return;
        }
        if ("ANULADO".equalsIgnoreCase(seleccionado.getEstado())) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Viaje ya anulado", "El viaje #" + seleccionado.getId() + " ya fue anulado anteriormente.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Anulación Controlada de Viaje");
        dialog.setHeaderText("Anular Viaje #" + seleccionado.getId() + " (" + seleccionado.getSucursal() + " - " + seleccionado.getTotalFormateado() + ")");
        dialog.setContentText("Motivo obligatorio de anulación:");

        Optional<String> motivo = dialog.showAndWait();
        if (motivo.isPresent()) {
            String resp = servicio.anularViaje(seleccionado.getId(), motivo.get(), usuarioActivo);
            if (resp.startsWith("OK:")) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Viaje anulado", resp.replace("OK: ", ""));
                cargarHistorialHoy();
                cargarColaboradoresDeSucursal();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo anular", resp);
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cargarColaboradoresDeSucursal() {
        boxColaboradores.getChildren().clear();
        checksColaboradores.clear();
        colaboradoresCargados.clear();

        sucursal seleccionada = cmbSucursal.getValue();
        if (seleccionada == null) {
            lblDisponibilidad.setText("Sin sucursal seleccionada");
            btnAutoSeleccionar.setDisable(true);
            boxColaboradores.getChildren().add(new Label("Primero seleccione una sucursal para ver los colaboradores."));
            actualizarResumenEnVivo();
            return;
        }

        List<colaborador> lista = servicio.listarColaboradoresPorSucursal(seleccionada.getId());
        colaboradoresCargados.addAll(lista);

        if (lista.isEmpty()) {
            lblDisponibilidad.setText("0 disponibles");
            btnAutoSeleccionar.setDisable(true);
            boxColaboradores.getChildren().add(new Label("No hay colaboradores registrados en esta sucursal."));
        } else {
            int disponibles = 0;
            int yaViajaron = 0;

            for (colaborador c : lista) {
                boolean viajeHoy = servicio.yaViajoHoy(c.getId());
                if (viajeHoy) {
                    yaViajaron++;
                } else {
                    disponibles++;
                }

                BigDecimal distFormateada = c.getDistanciaKm() != null
                        ? c.getDistanciaKm().setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

                String textoCheck = c.getNombre() + " — " + distFormateada.toPlainString() + " km"
                        + (viajeHoy ? "  [Ya viajó hoy]" : "");

                CheckBox chk = new CheckBox(textoCheck);
                chk.setStyle("-fx-font-size: 12px;");
                if (viajeHoy) {
                    chk.setDisable(true);
                    chk.setStyle("-fx-font-size: 12px; -fx-text-fill: #8d99ae;");
                } else {
                    chk.setOnAction(ev -> actualizarResumenEnVivo());
                }

                checksColaboradores.add(chk);
                boxColaboradores.getChildren().add(chk);
            }

            lblDisponibilidad.setText("(" + disponibles + " disponibles, " + yaViajaron + " ya viajaron hoy)");
            btnAutoSeleccionar.setDisable(disponibles == 0);
        }

        actualizarResumenEnVivo();
    }

    private void seleccionarHastaLimite() {
        BigDecimal acumulado = BigDecimal.ZERO;
        for (int i = 0; i < checksColaboradores.size(); i++) {
            CheckBox chk = checksColaboradores.get(i);
            if (chk.isDisabled()) {
                continue;
            }
            BigDecimal dist = colaboradoresCargados.get(i).getDistanciaKm();
            if (dist != null && acumulado.add(dist).compareTo(LIMITE_KM) <= 0) {
                chk.setSelected(true);
                acumulado = acumulado.add(dist);
            } else {
                chk.setSelected(false);
            }
        }
        actualizarResumenEnVivo();
    }

    private void actualizarResumenEnVivo() {
        BigDecimal sumaKm = BigDecimal.ZERO;
        int cantidadSeleccionados = 0;

        for (int i = 0; i < checksColaboradores.size(); i++) {
            CheckBox chk = checksColaboradores.get(i);
            if (!chk.isDisabled() && chk.isSelected()) {
                sumaKm = sumaKm.add(colaboradoresCargados.get(i).getDistanciaKm());
                cantidadSeleccionados++;
            }
        }

        sumaKm = sumaKm.setScale(2, RoundingMode.HALF_UP);
        lblKm.setText("Kilómetros seleccionados: " + sumaKm.toPlainString() + " km / " + LIMITE_KM.toPlainString() + " km");

        double progreso = sumaKm.divide(LIMITE_KM, 4, RoundingMode.HALF_UP).doubleValue();
        barraKm.setProgress(Math.min(progreso, 1.0));

        boolean excedeLimite = sumaKm.compareTo(LIMITE_KM) > 0;
        if (excedeLimite) {
            lblKm.setStyle("-fx-font-weight: bold; -fx-text-fill: #b00020;");
            barraKm.setStyle("-fx-accent: #c62828;");
        } else if (sumaKm.compareTo(new BigDecimal("80.00")) >= 0) {
            lblKm.setStyle("-fx-font-weight: bold; -fx-text-fill: #9a5b00;");
            barraKm.setStyle("-fx-accent: #ef6c00;");
        } else {
            lblKm.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f4e78;");
            barraKm.setStyle("-fx-accent: #1f4e78;");
        }

        transportista trans = cmbTransportista.getValue();
        if (trans != null && trans.getTarifaKm() != null) {
            BigDecimal estimado = sumaKm.multiply(trans.getTarifaKm()).setScale(2, RoundingMode.HALF_UP);
            lblTotalEstimado.setText("Total estimado a pagar: L " + estimado.toPlainString());
        } else {
            lblTotalEstimado.setText("Total estimado a pagar: L 0.00 (seleccione transportista)");
        }

        sucursal suc = cmbSucursal.getValue();
        if (suc == null) {
            btnRegistrar.setDisable(true);
            lblGuiaBoton.setText("Falta: seleccionar una sucursal.");
            lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c7a89;");
        } else if (cantidadSeleccionados == 0) {
            btnRegistrar.setDisable(true);
            lblGuiaBoton.setText("Falta: marcar al menos un colaborador.");
            lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c7a89;");
        } else if (excedeLimite) {
            btnRegistrar.setDisable(true);
            lblGuiaBoton.setText("Bloqueado: supera el límite de 100.00 km.");
            lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #b00020; -fx-font-weight: bold;");
        } else if (trans == null) {
            btnRegistrar.setDisable(true);
            lblGuiaBoton.setText("Falta: elegir un transportista.");
            lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c7a89;");
        } else {
            btnRegistrar.setDisable(false);
            lblGuiaBoton.setText("Listo para guardar (" + cantidadSeleccionados + " colaborador(es)).");
            lblGuiaBoton.setStyle("-fx-font-size: 11px; -fx-text-fill: #1b6e38; -fx-font-weight: bold;");
        }
    }

    private void limpiarSeleccion() {
        for (CheckBox chk : checksColaboradores) {
            if (!chk.isDisabled()) {
                chk.setSelected(false);
            }
        }
        cmbTransportista.getSelectionModel().clearSelection();
        actualizarResumenEnVivo();
    }

    private void manejarRegistroViaje() {
        List<colaborador> elegidos = new ArrayList<>();
        List<String> nombresElegidos = new ArrayList<>();
        for (int i = 0; i < checksColaboradores.size(); i++) {
            CheckBox chk = checksColaboradores.get(i);
            if (!chk.isDisabled() && chk.isSelected()) {
                colaborador col = colaboradoresCargados.get(i);
                elegidos.add(col);
                BigDecimal dist = col.getDistanciaKm().setScale(2, RoundingMode.HALF_UP);
                nombresElegidos.add(col.getNombre() + " (" + dist.toPlainString() + " km)");
            }
        }

        String mensaje = servicio.registrarViaje(
                cmbSucursal.getValue(),
                cmbTransportista.getValue(),
                elegidos,
                usuarioActivo
        );

        System.out.println(mensaje);

        if (mensaje.startsWith("Error")) {
            boolean esConexion = mensaje.startsWith("Error de conexión:");
            gridComprobante.setVisible(false);
            gridComprobante.setManaged(false);
            lblComprobanteDetalle.setVisible(true);
            lblComprobanteDetalle.setManaged(true);

            lblEstadoTitulo.setText(esConexion ? "⚠ Error de conexión con base de datos" : "No se pudo registrar el viaje");
            lblEstadoTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #b71c1c;");
            lblComprobanteDetalle.setText(mensaje.replaceFirst("^Error[^:]*:\\s*", ""));
            lblComprobanteDetalle.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #7f1d1d;");
            cardComprobante.setStyle("-fx-background-color: #fdecec; -fx-border-color: #e57373; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
        } else {
            String[] partes = mensaje.split(" \\| ");
            String encabezado = partes.length > 0 ? partes[0] : "Viaje registrado con éxito";

            String sucursalTxt = extraerValor(partes, "Sucursal: ", "-");
            String transportistaTxt = extraerValor(partes, "Transportista: ", "-");
            String totalKmTxt = extraerValor(partes, "Total km: ", "-");
            String totalPagarTxt = extraerValor(partes, "Total a pagar: ", "-");
            String fechaHoraTxt = extraerValor(partes, "Fecha y hora: ", "-");
            String pasajerosTxt = nombresElegidos.isEmpty()
                    ? extraerValor(partes, "Colaboradores: ", "-")
                    : String.join(", ", nombresElegidos);

            lblEstadoTitulo.setText("✔ " + encabezado);
            lblEstadoTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1b5e20;");

            lblComprobanteDetalle.setVisible(false);
            lblComprobanteDetalle.setManaged(false);

            gridComprobante.getChildren().clear();
            // Fila 0: Sucursal | Distancia total
            agregarCeldaGrid(gridComprobante, 0, 0, "Sucursal:", sucursalTxt, "#1e3a24", false);
            agregarCeldaGrid(gridComprobante, 2, 0, "Distancia:", totalKmTxt + " km", "#1e3a24", false);

            // Fila 1: Transportista | Total a pagar
            agregarCeldaGrid(gridComprobante, 0, 1, "Transportista:", transportistaTxt, "#1e3a24", false);
            agregarCeldaGrid(gridComprobante, 2, 1, "Total pagar:", totalPagarTxt, "#1b5e20", true);

            // Fila 2: Colaboradores | Registrado (hora)
            agregarCeldaGrid(gridComprobante, 0, 2, "Pasajeros:", pasajerosTxt, "#1e3a24", false);
            agregarCeldaGrid(gridComprobante, 2, 2, "Hora reg.:", fechaHoraTxt, "#3c5442", false);

            gridComprobante.setVisible(true);
            gridComprobante.setManaged(true);
            cardComprobante.setStyle("-fx-background-color: #edf7ed; -fx-border-color: #66bb6a; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");

            cargarColaboradoresDeSucursal();
            cmbTransportista.getSelectionModel().clearSelection();
            actualizarResumenEnVivo();
            cargarHistorialHoy();
        }
    }

    private void agregarCeldaGrid(GridPane grid, int colEtiqueta, int fila, String etiqueta, String valor, String colorValor, boolean resaltar) {
        Label lblKey = new Label(etiqueta);
        lblKey.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px; -fx-text-fill: #2e4d34;");

        Label lblVal = new Label(valor);
        lblVal.setWrapText(true);
        lblVal.setStyle("-fx-font-size: 11.5px; -fx-font-weight: " + (resaltar ? "bold" : "normal") + "; -fx-text-fill: " + colorValor + ";");

        grid.add(lblKey, colEtiqueta, fila);
        grid.add(lblVal, colEtiqueta + 1, fila);
    }

    private String extraerValor(String[] partes, String prefijo, String porDefecto) {
        for (String p : partes) {
            if (p.startsWith(prefijo)) {
                return p.substring(prefijo.length()).trim();
            }
        }
        return porDefecto;
    }

    public static void main(String[] args) {
        launch(args);
    }
}