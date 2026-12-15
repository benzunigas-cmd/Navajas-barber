package cl.navajas.barbershop.controller;

import cl.navajas.barbershop.exception.PersistenciaException;
import cl.navajas.barbershop.model.Cliente;
import cl.navajas.barbershop.model.Servicio;
import cl.navajas.barbershop.model.ServicioCorte;
import cl.navajas.barbershop.model.ServicioDetalle;
import cl.navajas.barbershop.model.ServicioExtra;
import cl.navajas.barbershop.repository.ServicioRepository;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private Pane panelCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Pane panelCorte;
    @FXML private ComboBox<ServicioCorte.EstiloCorte> cmbEstilo;
    @FXML private CheckBox chkLavado;
    @FXML private ComboBox<ServicioCorte.Adicional> cmbAdicional;
    @FXML private Pane panelDetalle;
    @FXML private ComboBox<ServicioDetalle.TipoDetalle> cmbTipoDetalle;
    @FXML private Pane panelExtra;
    @FXML private ComboBox<ServicioExtra.ConceptoExtra> cmbConcepto;
    @FXML private TextField txtCantidad;
    @FXML private ImageView imgFoto;

    private ServicioRepository repository;
    private Servicio servicioOriginal;   // null cuando es nuevo
    private byte[] imagen;
    private String codigoGuardado;       // null si se canceló

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll("Corte", "Detalle", "Extra");
        cmbTipo.setConverter(new NombresTipo());
        cmbEstilo.getItems().addAll(ServicioCorte.EstiloCorte.values());
        cmbAdicional.getItems().addAll(ServicioCorte.Adicional.values());
        cmbAdicional.setValue(ServicioCorte.Adicional.Ninguno);
        cmbTipoDetalle.getItems().addAll(ServicioDetalle.TipoDetalle.values());
        cmbConcepto.getItems().addAll(ServicioExtra.ConceptoExtra.values());
        cambiarTipo();
        cambiarCliente();
    }

    public void configurar(ServicioRepository repository, Servicio servicio) {
        this.repository = repository;
        this.servicioOriginal = servicio;
        cmbCliente.getItems().setAll(repository.listarClientes());

        if (servicio == null) {
            txtCodigo.setText(repository.sugerirCodigo());
        } else {
            cargarDatos(servicio);
        }
    }

    // Llena el formulario con el servicio que se va a editar
    private void cargarDatos(Servicio servicio) {
        txtCodigo.setText(servicio.getCodigo());
        txtCodigo.setDisable(true);                    // el código no se edita
        cmbTipo.setValue(servicio.getTipoServicio());
        cmbTipo.setDisable(true);                      // tampoco el tipo

        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getIdCliente() == servicio.getCliente().getIdCliente()) {
                cmbCliente.setValue(cliente);
            }
        }

        if (servicio instanceof ServicioCorte) {
            ServicioCorte corte = (ServicioCorte) servicio;
            cmbEstilo.setValue(corte.getEstiloCorte());
            chkLavado.setSelected(corte.isIncluyeLavado());
            cmbAdicional.setValue(corte.getAdicional());
        } else if (servicio instanceof ServicioDetalle) {
            ServicioDetalle detalle = (ServicioDetalle) servicio;
            cmbTipoDetalle.setValue(detalle.getTipoDetalle());
        } else if (servicio instanceof ServicioExtra) {
            ServicioExtra extra = (ServicioExtra) servicio;
            cmbConcepto.setValue(extra.getConceptoExtra());
            txtCantidad.setText(String.valueOf(extra.getCantidad()));
        }

        mostrarImagen(servicio.getImagen());
        cambiarTipo();
    }

    // Solo quedan habilitados los datos del tipo elegido
    @FXML
    private void cambiarTipo() {
        String tipo = cmbTipo.getValue();
        panelCorte.setDisable(!"Corte".equals(tipo));
        panelDetalle.setDisable(!"Detalle".equals(tipo));
        panelExtra.setDisable(!"Extra".equals(tipo));
    }

    @FXML
    private void cambiarCliente() {
        boolean esNuevo = chkNuevoCliente.isSelected();
        cmbCliente.setDisable(esNuevo);
        panelCliente.setDisable(!esNuevo);
    }

    @FXML
    private void elegirImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir imagen");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
        File archivo = selector.showOpenDialog(txtCodigo.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            byte[] bytes = Files.readAllBytes(archivo.toPath());
            if (new Image(new ByteArrayInputStream(bytes)).isError()) {
                Mensajes.error("El archivo no es una imagen válida. Elige un PNG o JPG.");
                return;
            }
            mostrarImagen(bytes);
        } catch (IOException e) {
            Mensajes.error("No se pudo leer la imagen.");
        }
    }

    private void mostrarImagen(byte[] bytes) {
        imagen = bytes;
        imgFoto.setImage(new Image(new ByteArrayInputStream(bytes)));
    }

    @FXML
    private void guardar() {
        try {
            Servicio servicio = crearServicio();
            if (servicioOriginal == null) {
                repository.registrar(servicio);
            } else {
                repository.actualizar(servicio);
            }
            codigoGuardado = servicio.getCodigo();
            cerrar();
        } catch (NumberFormatException e) {
            Mensajes.error("La cantidad debe ser un número entero entre 1 y 10.");
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            Mensajes.error(e.getMessage());
        }
    }

    // Arma el objeto según el tipo. El modelo valida cada dato.
    private Servicio crearServicio() {
        String codigo = txtCodigo.getText().trim();
        Cliente cliente = obtenerCliente();
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de servicio.");
        }

        Servicio servicio;
        if (tipo.equals("Corte")) {
            servicio = crearCorte(codigo, cliente);
        } else if (tipo.equals("Detalle")) {
            servicio = crearDetalle(codigo, cliente);
        } else {
            servicio = crearExtra(codigo, cliente);
        }
        servicio.setImagen(imagen);
        return servicio;
    }

    private Servicio crearCorte(String codigo, Cliente cliente) {
        if (servicioOriginal == null) {
            return new ServicioCorte(codigo, cliente, cmbEstilo.getValue(), chkLavado.isSelected(),
                    cmbAdicional.getValue());
        }
        // Al editar se conservan la fecha y el estado originales
        return new ServicioCorte(codigo, cliente, servicioOriginal.getFechaHora(), servicioOriginal.getEstado(),
                cmbEstilo.getValue(), chkLavado.isSelected(), cmbAdicional.getValue());
    }

    private Servicio crearDetalle(String codigo, Cliente cliente) {
        if (servicioOriginal == null) {
            return new ServicioDetalle(codigo, cliente, cmbTipoDetalle.getValue());
        }
        return new ServicioDetalle(codigo, cliente, servicioOriginal.getFechaHora(), servicioOriginal.getEstado(),
                cmbTipoDetalle.getValue());
    }

    private Servicio crearExtra(String codigo, Cliente cliente) {
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        if (servicioOriginal == null) {
            return new ServicioExtra(codigo, cliente, cmbConcepto.getValue(), cantidad);
        }
        return new ServicioExtra(codigo, cliente, servicioOriginal.getFechaHora(), servicioOriginal.getEstado(),
                cmbConcepto.getValue(), cantidad);
    }

    private Cliente obtenerCliente() {
        if (chkNuevoCliente.isSelected()) {
            return new Cliente(0, txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        if (cmbCliente.getValue() == null) {
            throw new IllegalArgumentException("Selecciona un cliente o marca \"Cliente nuevo\".");
        }
        return cmbCliente.getValue();
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    public String getCodigoGuardado() {
        return codigoGuardado;
    }
}
