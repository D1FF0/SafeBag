package cl.diego.safebag.controller;

import cl.diego.safebag.dao.PersistenciaException;
import cl.diego.safebag.model.*;
import cl.diego.safebag.repository.EquipajeRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtPeso;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<String> cbTipo;

    @FXML private TextField txtCompartimentos;
    @FXML private CheckBox chkCandado;
    @FXML private ComboBox<String> cbTamano;
    @FXML private CheckBox chkRuedas;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private CheckBox chkFragil;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensajeFormulario;

    private EquipajeRepository repository;
    private List<Equipaje> equipajesExistentes;
    private Equipaje equipajeEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Mochila", "Maleta", "Especial"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbTamano.setItems(FXCollections.observableArrayList("Cabina", "Mediana", "Grande"));
        cbCategoria.setItems(FXCollections.observableArrayList("Caja", "Instrumento Musical", "Equipo Deportivo"));

        actualizarCamposPorTipo();
    }

    public void inicializarDatos(EquipajeRepository repository, List<Equipaje> equipajesExistentes, Equipaje equipajeEditar) {
        this.repository = repository;
        this.equipajesExistentes = equipajesExistentes;
        this.equipajeEnEdicion = equipajeEditar;

        if (equipajeEnEdicion != null) {
            lblTituloFormulario.setText("Editar Equipaje");
            btnGuardar.setText("Guardar cambios");

            txtRutCliente.setText(equipajeEnEdicion.getCliente().getIdentificador());
            txtNombreCliente.setText(equipajeEnEdicion.getCliente().getNombre());
            txtTelefonoCliente.setText(equipajeEnEdicion.getCliente().getTelefono());

            txtCodigo.setText(equipajeEnEdicion.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(equipajeEnEdicion.getClass().getSimpleName());
            cbTipo.setDisable(true);
            txtDescripcion.setText(equipajeEnEdicion.getDescripcion());
            txtPeso.setText(String.valueOf(equipajeEnEdicion.getPeso()));
            txtHoras.setText(String.valueOf(equipajeEnEdicion.getHorasCustodia()));

            if (equipajeEnEdicion instanceof Mochila mochila) {
                txtCompartimentos.setText(String.valueOf(mochila.getCompartimentos()));
                chkCandado.setSelected(mochila.isTieneCandado());
            } else if (equipajeEnEdicion instanceof Maleta maleta) {
                cbTamano.setValue(maleta.getTamano());
                chkRuedas.setSelected(maleta.isTieneRuedas());
            } else if (equipajeEnEdicion instanceof Especial especial) {
                cbCategoria.setValue(especial.getCategoria());
                chkFragil.setSelected(especial.isEsFragil());
            }
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getCodigoProcesado() {
        return txtCodigo.getText().trim().toUpperCase();
    }

    @FXML
    private void onBuscarCliente() {
        String rut = txtRutCliente.getText().trim();
        if (rut.isEmpty()) {
            mostrarMensaje("Ingresa un RUT o Pasaporte para buscar.");
            return;
        }
        try {
            repository.buscarCliente(rut).ifPresentOrElse(
                    c -> {
                        txtNombreCliente.setText(c.getNombre());
                        txtTelefonoCliente.setText(c.getTelefono());
                        mostrarMensaje("Cliente encontrado: " + c.getNombre());
                    },
                    () -> mostrarMensaje("Cliente nuevo. Completa su nombre y teléfono.")
            );
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        Equipaje equipaje;
        try {
            equipaje = crearEquipajeDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        try {
            if (equipajeEnEdicion == null) {
                validarReglasDeNegocio(equipaje);
                repository.registrar(equipaje);
            } else {
                equipaje.setCodigo(equipajeEnEdicion.getCodigo());
                equipaje.setEstado(equipajeEnEdicion.getEstado());
                repository.actualizar(equipaje);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    private Equipaje crearEquipajeDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipaje.");
        }

        String rut = txtRutCliente.getText().trim();
        String nombreCliente = txtNombreCliente.getText().trim();
        String telefono = txtTelefonoCliente.getText().trim();
        if (rut.isEmpty() || nombreCliente.isEmpty()) {
            throw new IllegalArgumentException("El RUT/Pasaporte y el nombre del cliente son obligatorios.");
        }
        if (telefono.length() != 9 || !esSoloNumeros(telefono)) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        Cliente cliente = new Cliente(rut, nombreCliente, telefono);

        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.length() != 7 || !codigo.startsWith("BAG-") || !esSoloNumeros(codigo.substring(4))) {
            throw new IllegalArgumentException("El código debe tener el formato BAG-XXX (Ej: BAG-001).");
        }

        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            throw new IllegalArgumentException("La descripción del equipaje es obligatoria.");
        }

        double peso = leerDecimal(txtPeso.getText(), "El peso debe ser un número válido.");
        if (peso < 0.5 || peso > 50.0) {
            throw new IllegalArgumentException("El peso debe estar entre 0.5 y 50.0 kg.");
        }

        int horas = leerEntero(txtHoras.getText(), "Las horas de custodia deben ser un número entero.");
        if (horas < 1 || horas > 720) {
            throw new IllegalArgumentException("Las horas de custodia deben estar entre 1 y 720.");
        }

        return switch (tipo) {
            case "Mochila" -> {
                int compartimentos = leerEntero(txtCompartimentos.getText(), "Los compartimentos deben ser un número entero.");
                if (compartimentos < 1 || compartimentos > 10) {
                    throw new IllegalArgumentException("Los compartimentos deben estar entre 1 y 10.");
                }
                yield new Mochila(codigo, descripcion, peso, horas, "Recibido", cliente, chkCandado.isSelected(), compartimentos);
            }
            case "Maleta" -> {
                if (cbTamano.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona el tamaño de la maleta.");
                }
                yield new Maleta(codigo, descripcion, peso, horas, "Recibido", cliente, cbTamano.getValue(), chkRuedas.isSelected());
            }
            case "Especial" -> {
                if (cbCategoria.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona la categoría del equipaje especial.");
                }
                yield new Especial(codigo, descripcion, peso, horas, "Recibido", cliente, cbCategoria.getValue(), chkFragil.isSelected());
            }
            default -> throw new IllegalArgumentException("Tipo de equipaje no reconocido.");
        };
    }

    private void validarReglasDeNegocio(Equipaje nuevo) {
        boolean codigoDuplicado = equipajesExistentes.stream()
                .anyMatch(e -> e.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
        if (codigoDuplicado) {
            throw new IllegalArgumentException("Ya existe un equipaje registrado con el código " + nuevo.getCodigo() + ".");
        }

        long activosCliente = equipajesExistentes.stream()
                .filter(e -> !"Retirado".equals(e.getEstado()))
                .filter(e -> e.getCliente().getIdentificador().equalsIgnoreCase(nuevo.getCliente().getIdentificador()))
                .count();
        if (activosCliente >= 4) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo de 4 equipajes activos.");
        }

        String tipo = nuevo.getClass().getSimpleName();
        long activosTipo = equipajesExistentes.stream()
                .filter(e -> !"Retirado".equals(e.getEstado()))
                .filter(e -> e.getClass().getSimpleName().equals(tipo))
                .count();

        if ("Mochila".equals(tipo) && activosTipo >= 25) {
            throw new IllegalArgumentException("Capacidad máxima de 25 mochilas alcanzada.");
        }
        if ("Maleta".equals(tipo) && activosTipo >= 20) {
            throw new IllegalArgumentException("Capacidad máxima de 20 maletas alcanzada.");
        }
        if ("Especial".equals(tipo) && activosTipo >= 10) {
            throw new IllegalArgumentException("Capacidad máxima de 10 equipajes especiales alcanzada.");
        }
    }

    private boolean esSoloNumeros(String texto) {
        if (texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esMochila = "Mochila".equals(tipo);
        boolean esMaleta = "Maleta".equals(tipo);
        boolean esEspecial = "Especial".equals(tipo);

        txtCompartimentos.setDisable(!esMochila);
        chkCandado.setDisable(!esMochila);

        cbTamano.setDisable(!esMaleta);
        chkRuedas.setDisable(!esMaleta);

        cbCategoria.setDisable(!esEspecial);
        chkFragil.setDisable(!esEspecial);
    }

    private void mostrarMensaje(String mensaje) {
        if (lblMensajeFormulario != null) {
            lblMensajeFormulario.setText(mensaje);
        }
    }
}
