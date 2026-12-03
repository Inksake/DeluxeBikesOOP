package cl.duoc.tallerbicicletas.controller;

import cl.duoc.tallerbicicletas.dao.BicicletaDAO;
import cl.duoc.tallerbicicletas.dao.BicicletaDAOSqlite;
import cl.duoc.tallerbicicletas.dao.PersistenciaException;
import cl.duoc.tallerbicicletas.model.Bicicleta;
import cl.duoc.tallerbicicletas.model.BicicletaElectrica;
import cl.duoc.tallerbicicletas.model.BicicletaMontanya;
import cl.duoc.tallerbicicletas.service.ImagenService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz BicicletaDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: implementación de BicicletaDAO sobre SQLite (reemplaza al "null" del proyecto base).
    // =====================================================================
    private final BicicletaDAO dao = new BicicletaDAOSqlite();

    /** Copia las imágenes a la carpeta media y guarda su referencia en la base de datos. */
    private final ImagenService imagenes = new ImagenService();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");


    @FXML private TableColumn<Bicicleta, String> colSuspensiones;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtAnioFabricacion;
    @FXML private TextField txtPeso;
    @FXML private TextField txtAutonomia;
    @FXML private CheckBox chkBateriaCertificada;
    @FXML private CheckBox chkGarantiaExtendida;
    @FXML private TextField txtSuspensiones;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Label lblNombreImagen;
    @FXML private ImageView imgPreview;

    @FXML private TableView<Bicicleta> tabla;
    @FXML private TableColumn<Bicicleta, Integer> colId;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colCodigo;
    @FXML private TableColumn<Bicicleta, Integer> colAnioFabricacion;
    @FXML private TableColumn<Bicicleta, Double> colPeso;
    @FXML private TableColumn<Bicicleta, String> colCosto;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Bicicleta enEdicion;

    /** Imagen elegida en el formulario que aún no se copia a la carpeta media; null si no se eligió ninguna. */
    private File imagenSeleccionada;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(BicicletaElectrica.TIPO, BicicletaMontanya.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colAnioFabricacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colPeso.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeso()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantencion())));
        tabla.setPlaceholder(new Label("No hay bicicletas para mostrar."));
        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarImagenDe(actual));

        limpiarFormulario();
        cargarTabla();
        colSuspensiones.setCellValueFactory(cellData -> {
            String texto = (cellData.getValue() instanceof BicicletaMontanya bm)
                    ? String.valueOf(bm.getSuspensiones())
                    : "No aplica";
            return new SimpleStringProperty(texto);
        });
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Bicicleta bicicleta;
        try {
            bicicleta = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(bicicleta);
                String avisoImagen = guardarImagenSeleccionada(bicicleta.getId());
                cargarTabla();
                limpiarFormulario();
                mostrarResultado(describir(bicicleta) + " registrada correctamente.", avisoImagen);
            } else {
                bicicleta.setId(enEdicion.getId());
                dao.actualizar(bicicleta);
                String avisoImagen = guardarImagenSeleccionada(bicicleta.getId());
                cargarTabla();
                limpiarFormulario();
                mostrarResultado(describir(bicicleta) + " actualizada correctamente.", avisoImagen);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Bicicleta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una bicicleta de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtAnioFabricacion.setText(String.valueOf(seleccionada.getAnioFabricacion()));
        txtPeso.setText(String.valueOf(seleccionada.getPeso()));
        if (seleccionada instanceof BicicletaElectrica bicicletaElectrica) {
            txtAutonomia.setText(String.valueOf(bicicletaElectrica.getAutonomia()));
            chkBateriaCertificada.setSelected(bicicletaElectrica.isBateriaCertificada());
            chkGarantiaExtendida.setSelected(bicicletaElectrica.isGarantiaExtendida());
        } else if (seleccionada instanceof BicicletaMontanya bicicletaMontanya) {
            txtSuspensiones.setText(String.valueOf(bicicletaMontanya.getSuspensiones()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        imagenSeleccionada = null;
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Bicicleta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una bicicleta de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            boolean imagenEliminada = imagenes.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            if (imagenEliminada) {
                mostrarExito(describir(seleccionada) + " eliminada correctamente.");
            } else {
                mostrarError(describir(seleccionada) + " eliminada, pero no se pudo borrar su archivo de imagen.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onSeleccionarImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar imagen de la bicicleta");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File archivo = selector.showOpenDialog(txtCodigo.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        Image imagen = cargarImagen(archivo);
        if (imagen == null) {
            mostrarError("No se pudo leer la imagen seleccionada.");
            return;
        }
        imagenSeleccionada = archivo;
        imgPreview.setImage(imagen);
        lblNombreImagen.setText("Nueva imagen: " + archivo.getName());
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los registros desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de BicicletaDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Bicicleta crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        int anioFabricacion = leerEntero(txtAnioFabricacion.getText(), "Año: debe ser un número entero.");
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número.");

        if (BicicletaElectrica.TIPO.equals(tipo)) {
            return new BicicletaElectrica(codigo, anioFabricacion, peso, leerEntero(txtAutonomia.getText(), "Autonomía: debe ser un número entero."), chkBateriaCertificada.isSelected(), chkGarantiaExtendida.isSelected());
        }
        return new BicicletaMontanya(codigo, anioFabricacion, peso, leerEntero(txtSuspensiones.getText(), "Suspensiones: debe ser un número entero."));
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
        boolean esTipo1 = BicicletaElectrica.TIPO.equals(cbTipo.getValue());
        boolean esTipo2 = BicicletaMontanya.TIPO.equals(cbTipo.getValue());
        txtAutonomia.setDisable(!esTipo1);
        chkBateriaCertificada.setDisable(!esTipo1);
        chkGarantiaExtendida.setDisable(!esTipo1);
        txtSuspensiones.setDisable(!esTipo2);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtAnioFabricacion.clear();
        txtPeso.clear();
        txtAutonomia.clear();
        chkBateriaCertificada.setSelected(false);
        chkGarantiaExtendida.setSelected(false);
        txtSuspensiones.clear();
        imagenSeleccionada = null;
        imgPreview.setImage(null);
        lblNombreImagen.setText("Ninguna imagen seleccionada");
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    /**
     * Copia la imagen elegida a la carpeta media y guarda su referencia.
     *
     * @return null si todo salió bien (o no se eligió imagen); si falla, un aviso para el área de mensajes.
     */
    private String guardarImagenSeleccionada(int id) {
        if (imagenSeleccionada == null) {
            return null;
        }
        try {
            imagenes.guardar(id, imagenSeleccionada);
            return null;
        } catch (PersistenciaException e) {
            return "La imagen no pudo guardarse: " + e.getMessage();
        }
    }

    /** Muestra en la vista previa la imagen almacenada de la bicicleta seleccionada en la tabla. */
    private void mostrarImagenDe(Bicicleta bicicleta) {
        if (enEdicion != null) {
            return; // mientras se edita, la vista previa pertenece al formulario
        }
        imgPreview.setImage(null);
        lblNombreImagen.setText("Ninguna imagen seleccionada");
        if (bicicleta == null) {
            return;
        }
        try {
            File archivo = imagenes.obtener(bicicleta.getId());
            if (archivo == null) {
                lblNombreImagen.setText("Sin imagen");
                return;
            }
            Image imagen = cargarImagen(archivo);
            if (imagen == null) {
                lblNombreImagen.setText("No se pudo leer la imagen");
                return;
            }
            imgPreview.setImage(imagen);
            lblNombreImagen.setText("Imagen: " + archivo.getName());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** @return la imagen cargada desde el archivo, o null si no se pudo leer. */
    private Image cargarImagen(File archivo) {
        Image imagen = new Image(archivo.toURI().toString(), 220, 150, true, true);
        return imagen.isError() ? null : imagen;
    }

    private String describir(Bicicleta registro) {
        return registro.getCodigo() + " (" + registro.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    /** Informa el resultado de registrar o editar; si la imagen falló, el aviso se muestra como error. */
    private void mostrarResultado(String mensaje, String avisoImagen) {
        if (avisoImagen == null) {
            mostrarExito(mensaje);
        } else {
            mostrarError(mensaje + " " + avisoImagen);
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
