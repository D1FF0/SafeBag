package cl.diego.safebag.controller;

import cl.diego.safebag.dao.EquipajeMysqlDAO;
import cl.diego.safebag.dao.PersistenciaException;
import cl.diego.safebag.model.*;
import cl.diego.safebag.repository.EquipajeRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SafeBagController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final List<String> ESTADOS = List.of("Recibido", "En custodia", "Listo para retiro", "Retirado");

    @FXML private Label lblCuposMochilas;
    @FXML private Label lblCuposMaletas;
    @FXML private Label lblCuposEspeciales;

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

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private TableView<Equipaje> tabla;
    @FXML private TableColumn<Equipaje, String> colCodigo;
    @FXML private TableColumn<Equipaje, String> colTipo;
    @FXML private TableColumn<Equipaje, String> colDescripcion;
    @FXML private TableColumn<Equipaje, String> colCliente;
    @FXML private TableColumn<Equipaje, Integer> colHoras;
    @FXML private TableColumn<Equipaje, String> colSeguro;
    @FXML private TableColumn<Equipaje, String> colTotal;
    @FXML private TableColumn<Equipaje, String> colEstado;

    @FXML private Label lblMensaje;

    private final EquipajeRepository repository = new EquipajeRepository(new EquipajeMysqlDAO());
    private Equipaje equipajeEnEdicion;
    private final ObservableList<Equipaje> equipajes = FXCollections.observableArrayList();
    private FilteredList<Equipaje> equipajesFiltrados;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Mochila", "Maleta", "Especial"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbTamano.setItems(FXCollections.observableArrayList("Cabina", "Mediana", "Grande"));
        cbCategoria.setItems(FXCollections.observableArrayList("Caja", "Instrumento Musical", "Equipo Deportivo"));
        cbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Recibido", "En custodia", "Listo para retiro", "Retirado"));
        cbFiltroEstado.setValue("Todos");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClass().getSimpleName()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colHoras.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getHorasCustodia()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        colSeguro.setCellValueFactory(c -> {
            if (c.getValue() instanceof Asegurable asegurable) {
                return new SimpleStringProperty("Cubre " + formatearMonto(asegurable.calcularMontoSeguro()));
            }
            return new SimpleStringProperty("Sin seguro");
        });

        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularCosto())));

        tabla.setPlaceholder(new Label("No hay equipajes registrados para mostrar."));

        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Equipaje item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-recibido", "fila-custodia", "fila-listo", "fila-retirado");
                if (!empty && item != null && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case "Recibido" -> getStyleClass().add("fila-recibido");
                        case "En custodia" -> getStyleClass().add("fila-custodia");
                        case "Listo para retiro" -> getStyleClass().add("fila-listo");
                        case "Retirado" -> getStyleClass().add("fila-retirado");
                    }
                }
            }
        });

        equipajesFiltrados = new FilteredList<>(equipajes, p -> true);
        tabla.setItems(equipajesFiltrados);

        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());
        cbFiltroEstado.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());

        limpiarFormulario();
        actualizarCupos();
        cargarEquipajes();
    }

    private void cargarEquipajes() {
        try {
            equipajes.setAll(repository.listarTodos());
            actualizarCupos();
            tabla.refresh();
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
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
                cargarEquipajes();
                limpiarFormulario();
                mostrarMensaje(describir(equipaje) + " registrado correctamente.");
            } else {
                equipaje.setCodigo(equipajeEnEdicion.getCodigo());
                equipaje.setEstado(equipajeEnEdicion.getEstado());
                repository.actualizar(equipaje);
                cargarEquipajes();
                limpiarFormulario();
                mostrarMensaje(describir(equipaje) + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un equipaje de la tabla para editar.");
            return;
        }
        equipajeEnEdicion = seleccionado;

        txtRutCliente.setText(seleccionado.getCliente().getIdentificador());
        txtNombreCliente.setText(seleccionado.getCliente().getNombre());
        txtTelefonoCliente.setText(seleccionado.getCliente().getTelefono());

        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        cbTipo.setValue(seleccionado.getClass().getSimpleName());
        cbTipo.setDisable(true);
        txtDescripcion.setText(seleccionado.getDescripcion());
        txtPeso.setText(String.valueOf(seleccionado.getPeso()));
        txtHoras.setText(String.valueOf(seleccionado.getHorasCustodia()));

        if (seleccionado instanceof Mochila mochila) {
            txtCompartimentos.setText(String.valueOf(mochila.getCompartimentos()));
            chkCandado.setSelected(mochila.isTieneCandado());
        } else if (seleccionado instanceof Maleta maleta) {
            cbTamano.setValue(maleta.getTamano());
            chkRuedas.setSelected(maleta.isTieneRuedas());
        } else if (seleccionado instanceof Especial especial) {
            cbCategoria.setValue(especial.getCategoria());
            chkFragil.setSelected(especial.isEsFragil());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtDescripcion.requestFocus();
        mostrarMensaje("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Equipaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un equipaje de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar equipaje " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Se eliminará el registro de " + seleccionado.getDescripcion()
                + " perteneciente a " + seleccionado.getCliente().getNombre() + ".");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarMensaje("Eliminación cancelada.");
            return;
        }

        try {
            repository.eliminar(seleccionado.getCodigo());
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
            return;
        }
        if (equipajeEnEdicion != null && equipajeEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
            limpiarFormulario();
        }
        cargarEquipajes();
        mostrarMensaje(describir(seleccionado) + " eliminado correctamente.");
    }

    @FXML
    private void onAvanzarEstado() {
        Equipaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un equipaje de la tabla para cambiar su estado.");
            return;
        }
        int indice = ESTADOS.indexOf(seleccionado.getEstado());
        if (indice >= ESTADOS.size() - 1) {
            mostrarMensaje("El equipaje " + seleccionado.getCodigo() + " ya se encuentra Retirado.");
            return;
        }
        String nuevoEstado = ESTADOS.get(indice + 1);
        String estadoAnterior = seleccionado.getEstado();
        seleccionado.setEstado(nuevoEstado);
        try {
            repository.actualizar(seleccionado);
        } catch (PersistenciaException e) {
            seleccionado.setEstado(estadoAnterior);
            mostrarMensaje(e.getMessage());
            return;
        }
        cargarEquipajes();
        mostrarMensaje("Estado de " + seleccionado.getCodigo() + " actualizado a: " + nuevoEstado + ".");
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
        boolean codigoDuplicado = equipajes.stream()
                .anyMatch(e -> e.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
        if (codigoDuplicado) {
            throw new IllegalArgumentException("Ya existe un equipaje registrado con el código " + nuevo.getCodigo() + ".");
        }

        long activosCliente = equipajes.stream()
                .filter(e -> !"Retirado".equals(e.getEstado()))
                .filter(e -> e.getCliente().getIdentificador().equalsIgnoreCase(nuevo.getCliente().getIdentificador()))
                .count();
        if (activosCliente >= 4) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo de 4 equipajes activos.");
        }

        String tipo = nuevo.getClass().getSimpleName();
        long activosTipo = equipajes.stream()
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

    private void limpiarFormulario() {
        equipajeEnEdicion = null;
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();

        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtDescripcion.clear();
        txtPeso.clear();
        txtHoras.clear();

        txtCompartimentos.clear();
        chkCandado.setSelected(false);
        cbTamano.setValue(null);
        chkRuedas.setSelected(false);
        cbCategoria.setValue(null);
        chkFragil.setSelected(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private void aplicarFiltros() {
        String busqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String estado = cbFiltroEstado.getValue();

        equipajesFiltrados.setPredicate(e -> {
            boolean coincideEstado = (estado == null || "Todos".equals(estado)) || estado.equals(e.getEstado());
            boolean coincideTexto = busqueda.isEmpty()
                    || e.getCodigo().toLowerCase().contains(busqueda)
                    || e.getCliente().getIdentificador().toLowerCase().contains(busqueda)
                    || e.getCliente().getNombre().toLowerCase().contains(busqueda);
            return coincideEstado && coincideTexto;
        });
    }

    private void actualizarCupos() {
        long mochilas = equipajes.stream().filter(e -> !"Retirado".equals(e.getEstado()) && e instanceof Mochila).count();
        long maletas = equipajes.stream().filter(e -> !"Retirado".equals(e.getEstado()) && e instanceof Maleta).count();
        long especiales = equipajes.stream().filter(e -> !"Retirado".equals(e.getEstado()) && e instanceof Especial).count();

        if (lblCuposMochilas != null) lblCuposMochilas.setText("Mochilas: " + mochilas + "/25");
        if (lblCuposMaletas != null) lblCuposMaletas.setText("Maletas: " + maletas + "/20");
        if (lblCuposEspeciales != null) lblCuposEspeciales.setText("Especiales: " + especiales + "/10");
    }

    private String describir(Equipaje equipaje) {
        return equipaje.getCodigo() + " (" + equipaje.getClass().getSimpleName() + ")";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarMensaje(String mensaje) {
        if (lblMensaje != null) {
            lblMensaje.setText(mensaje);
        }
    }
}