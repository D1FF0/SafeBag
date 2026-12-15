package cl.diego.safebag.controller;

import cl.diego.safebag.Main;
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
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SafeBagController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final List<String> ESTADOS = List.of("Recibido", "En custodia", "Listo para retiro", "Retirado");

    @FXML private Label lblCuposMochilas;
    @FXML private Label lblCuposMaletas;
    @FXML private Label lblCuposEspeciales;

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
    private final ObservableList<Equipaje> equipajes = FXCollections.observableArrayList();
    private FilteredList<Equipaje> equipajesFiltrados;

    @FXML
    private void initialize() {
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
    private void onNuevoEquipaje() {
        abrirFormularioModal(null);
    }

    @FXML
    private void onEditar() {
        Equipaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un equipaje de la tabla para editar.");
            return;
        }
        abrirFormularioModal(seleccionado);
    }

    private void abrirFormularioModal(Equipaje equipajeEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("formulario-view.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, equipajes, equipajeEditar);

            Stage modal = new Stage();
            modal.setTitle(equipajeEditar == null ? "Registrar Nuevo Equipaje" : "Editar Equipaje " + equipajeEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tabla.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarEquipajes();
                String accion = equipajeEditar == null ? "registrado" : "actualizado";
                mostrarMensaje("Equipaje " + controller.getCodigoProcesado() + " " + accion + " correctamente.");
            }
        } catch (IOException e) {
            mostrarMensaje("Error al abrir el formulario: " + e.getMessage());
        }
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
            cargarEquipajes();
            mostrarMensaje(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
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
            cargarEquipajes();
            mostrarMensaje("Estado de " + seleccionado.getCodigo() + " actualizado a: " + nuevoEstado + ".");
        } catch (PersistenciaException e) {
            seleccionado.setEstado(estadoAnterior);
            mostrarMensaje(e.getMessage());
        }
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