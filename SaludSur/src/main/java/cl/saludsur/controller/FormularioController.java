package cl.saludsur.controller;

import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.excepciones.ReglaNegocioException;
import cl.saludsur.modelo.Atencion;
import cl.saludsur.modelo.ConsultaGeneral;
import cl.saludsur.modelo.Especialidad;
import cl.saludsur.modelo.ExamenLaboratorio;
import cl.saludsur.modelo.Paciente;
import cl.saludsur.modelo.Prevision;
import cl.saludsur.modelo.ProcedimientoDental;
import cl.saludsur.modelo.TipoMuestra;
import cl.saludsur.modelo.Validador;
import cl.saludsur.repository.SaludSurRepository;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;

public class FormularioController {

    private static final String TIPO_CONSULTA = "Consulta general";
    private static final String TIPO_DENTAL = "Procedimiento dental";
    private static final String TIPO_EXAMEN = "Examen de laboratorio";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtFolio;
    @FXML private TextField txtFecha;
    @FXML private TextField txtHora;

    @FXML private ComboBox<Paciente> cmbPaciente;
    @FXML private CheckBox chkNuevoPaciente;
    @FXML private Pane panelNuevoPaciente;
    @FXML private TextField txtRut;
    @FXML private TextField txtPrimerNombre;
    @FXML private TextField txtSegundoNombre;
    @FXML private TextField txtApellidoPaterno;
    @FXML private TextField txtApellidoMaterno;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<Prevision> cmbPrevision;

    @FXML private Pane panelConsulta;
    @FXML private ComboBox<Especialidad> cmbEspecialidad;
    @FXML private CheckBox chkReceta;
    @FXML private Pane panelDental;
    @FXML private TextField txtPieza;
    @FXML private CheckBox chkAnestesia;
    @FXML private Pane panelExamen;
    @FXML private ComboBox<TipoMuestra> cmbMuestra;
    @FXML private CheckBox chkAyuno;

    @FXML private Label lblError;

    private final SaludSurRepository repositorio;
    private boolean guardado;

    public FormularioController(SaludSurRepository repositorio) {
        this.repositorio = repositorio;
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TIPO_CONSULTA, TIPO_DENTAL, TIPO_EXAMEN);
        cmbEspecialidad.getItems().addAll(Especialidad.values());
        cmbMuestra.getItems().addAll(TipoMuestra.values());
        cmbPrevision.getItems().addAll(Prevision.values());

        panelNuevoPaciente.visibleProperty().bind(chkNuevoPaciente.selectedProperty());
        panelNuevoPaciente.managedProperty().bind(chkNuevoPaciente.selectedProperty());
        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> alSeleccionarTipo());

        cargarPacientes();
        habilitarDatosDelTipo(null);

        chkNuevoPaciente.selectedProperty().addListener((observable, anterior, nuevo) ->
                cmbPaciente.setDisable(nuevo));
    }

    private void cargarPacientes() {
        try {
            cmbPaciente.getItems().setAll(repositorio.obtenerPacientes());
        } catch (AccesoDatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    private void alSeleccionarTipo() {
        String tipo = cmbTipo.getValue();
        habilitarDatosDelTipo(tipo);

        if (tipo != null) {
            try {
                txtFolio.setText(repositorio.sugerirFolio(prefijoDe(tipo)));
            } catch (AccesoDatosException e) {
                lblError.setText(e.getMessage());
            }
        }
    }

    private void habilitarDatosDelTipo(String tipo) {
        panelConsulta.setDisable(!TIPO_CONSULTA.equals(tipo));
        panelDental.setDisable(!TIPO_DENTAL.equals(tipo));
        panelExamen.setDisable(!TIPO_EXAMEN.equals(tipo));
    }

    private String prefijoDe(String tipo) {
        return switch (tipo) {
            case TIPO_CONSULTA -> ConsultaGeneral.PREFIJO;
            case TIPO_DENTAL -> ProcedimientoDental.PREFIJO;
            default -> ExamenLaboratorio.PREFIJO;
        };
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            registrarNuevaAtencion();
            guardado = true;
            cerrar();
        } catch (DatoInvalidoException | ReglaNegocioException e) {
            lblError.setText(e.getMessage());
        } catch (AccesoDatosException e) {
            Dialogos.error(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) lblError.getScene().getWindow()).close();
    }

    private void registrarNuevaAtencion() throws DatoInvalidoException, ReglaNegocioException, AccesoDatosException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new DatoInvalidoException("Debe seleccionar el tipo de atención.");
        }
        String folio = Validador.validarFolio(txtFolio.getText(), prefijoDe(tipo));
        LocalDate fecha = Validador.parsearFecha(txtFecha.getText());
        Validador.validarFechaCita(fecha, LocalDate.now());
        LocalTime hora = Validador.parsearHora(txtHora.getText());
        Validador.validarHora(hora);

        Paciente paciente = obtenerPaciente();
        Atencion nueva = construirAtencion(tipo, folio, fecha, hora, paciente);
        repositorio.registrarAtencion(nueva);
    }

    private Paciente obtenerPaciente() throws DatoInvalidoException, ReglaNegocioException, AccesoDatosException {
        if (!chkNuevoPaciente.isSelected()) {
            Paciente elegido = cmbPaciente.getValue();
            if (elegido == null) {
                throw new DatoInvalidoException("Debe seleccionar un paciente o registrar uno nuevo.");
            }
            return elegido;
        }

        Paciente nuevo = leerNuevoPaciente();
        repositorio.registrarPaciente(nuevo);
        cmbPaciente.getItems().add(nuevo);
        cmbPaciente.setValue(nuevo);
        chkNuevoPaciente.setSelected(false);
        return nuevo;
    }

    private Paciente leerNuevoPaciente() throws DatoInvalidoException {
        String rutTexto = Validador.validarTexto(txtRut.getText(), "RUT").replace(".", "").replace(" ", "");
        String[] partes = rutTexto.split("-");
        if (partes.length != 2 || partes[1].length() != 1) {
            throw new DatoInvalidoException("El RUT debe tener el formato 12345678-5.");
        }
        int numero = Validador.parsearEntero(partes[0], "RUT");
        char dv = partes[1].toUpperCase().charAt(0);
        int telefono = Validador.parsearEntero(txtTelefono.getText(), "Teléfono");

        return new Paciente(numero, dv, txtPrimerNombre.getText(), txtSegundoNombre.getText(),
                txtApellidoPaterno.getText(), txtApellidoMaterno.getText(), telefono, cmbPrevision.getValue());
    }

    private Atencion construirAtencion(String tipo, String folio, LocalDate fecha, LocalTime hora, Paciente paciente)
            throws DatoInvalidoException {
        return switch (tipo) {
            case TIPO_CONSULTA -> new ConsultaGeneral(folio, fecha, hora, paciente,
                    cmbEspecialidad.getValue(), chkReceta.isSelected());
            case TIPO_DENTAL -> new ProcedimientoDental(folio, fecha, hora, paciente,
                    Validador.parsearEntero(txtPieza.getText(), "Pieza dental"), chkAnestesia.isSelected());
            default -> new ExamenLaboratorio(folio, fecha, hora, paciente,
                    cmbMuestra.getValue(), chkAyuno.isSelected());
        };
    }

}
