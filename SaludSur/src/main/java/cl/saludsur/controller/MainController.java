package cl.saludsur.controller;

import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.excepciones.ReglaNegocioException;
import cl.saludsur.modelo.Atencion;
import cl.saludsur.modelo.Preparable;
import cl.saludsur.modelo.Validador;
import cl.saludsur.repository.SaludSurRepository;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Atencion> tblAtenciones;
    @FXML private TableColumn<Atencion, String> colFolio;
    @FXML private TableColumn<Atencion, String> colTipo;
    @FXML private TableColumn<Atencion, String> colPaciente;
    @FXML private TableColumn<Atencion, LocalDate> colFecha;
    @FXML private TableColumn<Atencion, LocalTime> colHora;
    @FXML private TableColumn<Atencion, String> colEstado;
    @FXML private TableColumn<Atencion, Integer> colArancel;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private Label lblIndicaciones;

    private final SaludSurRepository repositorio;
    private final ObservableList<Atencion> atenciones = FXCollections.observableArrayList();
    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(new Locale("es", "CL"));
    private FilteredList<Atencion> filtradas;

    public MainController(SaludSurRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarBusqueda();
        configurarBotones();
        recargar();
    }

    private void configurarColumnas() {
        colFolio.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFolio()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colPaciente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getPaciente().getNombreCompleto()));
        colFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFechaCita()));
        colHora.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getHoraCita()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().getEtiqueta()));
        colArancel.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularArancel()));

        colFecha.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia || fecha == null ? null : fecha.format(Validador.FORMATO_FECHA));
            }
        });
        colHora.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalTime hora, boolean vacia) {
                super.updateItem(hora, vacia);
                setText(vacia || hora == null ? null : hora.format(Validador.FORMATO_HORA));
            }
        });
        colArancel.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor));
                setStyle("-fx-alignment: CENTER-RIGHT; -fx-padding: 0 14 0 0;");
            }
        });
    }

    private void configurarBusqueda() {
        filtradas = new FilteredList<>(atenciones, a -> true);
        SortedList<Atencion> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblAtenciones.comparatorProperty());
        tblAtenciones.setItems(ordenadas);

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            filtradas.setPredicate(atencion -> coincide(atencion, nuevo));
            actualizarMensajeResultados();
        });
    }

    private boolean coincide(Atencion atencion, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        String rutBuscado = buscado.replace(".", "").replace("-", "");
        return atencion.getFolio().toLowerCase().contains(buscado)
                || atencion.getPaciente().getNombreCompleto().toLowerCase().contains(buscado)
                || (!rutBuscado.isEmpty() && (atencion.getPaciente().getRut() + "" + atencion.getPaciente().getDv())
                .toLowerCase().contains(rutBuscado));
    }

    private void configurarBotones() {
        BooleanBinding sinSeleccion = tblAtenciones.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnAvanzar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        tblAtenciones.getSelectionModel().selectedItemProperty().addListener((observable, anterior, actual) ->
                mostrarIndicaciones(actual));
    }

    private void mostrarIndicaciones(Atencion atencion) {
        if (atencion instanceof Preparable preparable) {
            lblIndicaciones.setText("Indicaciones previas: " + preparable.indicacionesPrevias());
        } else if (atencion != null) {
            lblIndicaciones.setText("Esta atención no requiere preparación previa.");
        } else {
            lblIndicaciones.setText("");
        }
    }

    private void recargar() {
        try {
            atenciones.setAll(repositorio.obtenerAtenciones());
            actualizarMensajeResultados();
        } catch (AccesoDatosException e) {
            atenciones.clear();
            lblMensaje.setText("No se pudo conectar con la base de datos.");
            Dialogos.error(e.getMessage() + "\n\nRevise que MySQL esté encendido y que la base 'saludsur' exista.");
        }
    }

    private void actualizarMensajeResultados() {
        lblMensaje.setText(filtradas.size() + " de " + atenciones.size() + " atenciones");
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Atencion seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Atencion seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        try {
            seleccionada.avanzarEstado();
            repositorio.actualizarAtencion(seleccionada);
            lblMensaje.setText("La atención " + seleccionada.getFolio() + " pasó a '"
                    + seleccionada.getEstado().getEtiqueta() + "'.");
        } catch (ReglaNegocioException | DatoInvalidoException e) {
            Dialogos.advertencia(e.getMessage());
        } catch (AccesoDatosException e) {
            Dialogos.error(e.getMessage());
        }
        recargarConservandoMensaje();
    }

    @FXML
    private void onEliminar() {
        Atencion seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        boolean confirmado = Dialogos.confirmar("¿Desea eliminar la atención " + seleccionada.getFolio()
                + " de " + seleccionada.getPaciente().getNombreCompleto() + "?\nEsta acción no se puede deshacer.",
                "Eliminar");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarAtencion(seleccionada.getFolio());
            recargar();
            lblMensaje.setText("La atención " + seleccionada.getFolio() + " fue eliminada.");
        } catch (AccesoDatosException e) {
            Dialogos.error(e.getMessage());
        }
    }

    private void recargarConservandoMensaje() {
        String mensaje = lblMensaje.getText();
        recargar();
        lblMensaje.setText(mensaje);
    }

    private void abrirFormulario(Atencion atencion) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/saludsur/view/formulario-view.fxml"));
            cargador.setControllerFactory(tipo -> new FormularioController(repositorio, atencion));
            Parent raiz = cargador.load();
            FormularioController controlador = cargador.getController();

            Stage ventana = new Stage();
            ventana.initOwner(tblAtenciones.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(atencion == null ? "Nueva atención" : "Editar atención " + atencion.getFolio());
            ventana.setScene(new Scene(raiz, 720, 800));
            ventana.setMinHeight(560);
            ventana.setMinWidth(680);
            ventana.showAndWait();

            recargar();
            if (controlador.isGuardado()) {
                lblMensaje.setText(atencion == null ? "Atención registrada correctamente."
                        : "Atención actualizada correctamente.");
            }
        } catch (IOException e) {
            Dialogos.error("No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
