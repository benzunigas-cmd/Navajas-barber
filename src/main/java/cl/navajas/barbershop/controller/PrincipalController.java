package cl.navajas.barbershop.controller;

import cl.navajas.barbershop.exception.PersistenciaException;
import cl.navajas.barbershop.model.Cliente;
import cl.navajas.barbershop.model.EstadoServicio;
import cl.navajas.barbershop.model.Servicio;
import cl.navajas.barbershop.repository.ServicioRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

public class PrincipalController {

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblCaja;
    @FXML private Label lblPendiente;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private CheckBox chkSoloHoy;
    @FXML private TableView<Servicio> tabla;
    @FXML private TableColumn<Servicio, String> colCodigo;
    @FXML private TableColumn<Servicio, String> colTipo;
    @FXML private TableColumn<Servicio, String> colDetalle;
    @FXML private TableColumn<Servicio, Cliente> colCliente;
    @FXML private TableColumn<Servicio, String> colEstado;
    @FXML private TableColumn<Servicio, Integer> colMonto;
    @FXML private ImageView imgVista;
    @FXML private Label lblVista;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    private ServicioRepository repository;
    private final ObservableList<Servicio> datosTabla = FXCollections.observableArrayList();

    // JavaFX lo llama solo al cargar la vista
    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        tabla.setItems(datosTabla);

        cmbFiltroTipo.getItems().addAll("Todos", "Corte", "Detalle", "Extra");
        cmbFiltroTipo.setConverter(new NombresTipo());
        cmbFiltroTipo.setValue("Todos");

        configurarColoresPorEstado();

        tabla.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Servicio>() {
            @Override
            public void changed(ObservableValue<? extends Servicio> obs, Servicio anterior, Servicio actual) {
                mostrarSeleccion(actual);
            }
        });
        mostrarSeleccion(null);
    }

    // Recibe el repository desde MainApp
    public void iniciar(ServicioRepository repository) {
        this.repository = repository;
        try {
            repository.cargar();
            refrescar();
            lblMensaje.setText("Datos cargados correctamente.");
        } catch (PersistenciaException e) {
            lblMensaje.setText("Sin conexión con la base de datos.");
            Mensajes.error(e.getMessage());
        }
    }

    // Cada fila recibe una clase CSS según su estado
    private void configurarColoresPorEstado() {
        tabla.setRowFactory(new Callback<TableView<Servicio>, TableRow<Servicio>>() {
            @Override
            public TableRow<Servicio> call(TableView<Servicio> vista) {
                return new TableRow<Servicio>() {
                    @Override
                    protected void updateItem(Servicio servicio, boolean vacia) {
                        super.updateItem(servicio, vacia);
                        getStyleClass().removeAll("Registrado", "En_Atencion", "Listo_Cobro", "Cobrado");
                        if (!vacia && servicio != null) {
                            getStyleClass().add(servicio.getEstado());
                        }
                    }
                };
            }
        });
    }

    @FXML
    private void filtrar() {
        if (repository == null) {
            return;
        }
        datosTabla.setAll(repository.filtrar(txtBuscar.getText(), cmbFiltroTipo.getValue(), chkSoloHoy.isSelected()));
    }

    // Vuelve a pintar la tabla y los indicadores
    private void refrescar() {
        filtrar();
        tabla.refresh();
        lblCantidad.setText(String.valueOf(repository.contar()));
        lblTotal.setText(pesos(repository.calcularTotal()));
        lblCaja.setText(pesos(repository.calcularTotal(LocalDate.now(), true)));
        lblPendiente.setText(pesos(repository.calcularTotal(LocalDate.now(), false)));
        mostrarSeleccion(tabla.getSelectionModel().getSelectedItem());
    }

    private String pesos(int monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }

    private void mostrarSeleccion(Servicio servicio) {
        boolean bloqueado = servicio == null || EstadoServicio.COBRADO.equals(servicio.getEstado());
        btnAvanzar.setDisable(bloqueado);
        btnEditar.setDisable(bloqueado);
        btnEliminar.setDisable(bloqueado);

        if (servicio == null) {
            imgVista.setImage(null);
            lblVista.setText("Selecciona un servicio");
        } else {
            imgVista.setImage(new Image(new ByteArrayInputStream(servicio.getImagen())));
            lblVista.setText(servicio.getCodigo() + " · " + servicio.getDescripcion()
                    + "\n" + servicio.getCliente().getNombre() + " · " + pesos(servicio.calcularMonto()));
        }
    }

    @FXML
    private void nuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    // servicio == null significa que es un registro nuevo
    private void abrirFormulario(Servicio servicio) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("/cl/navajas/barbershop/view/formulario.fxml"));
            Parent raiz = cargador.load();

            FormularioController formulario = cargador.getController();
            formulario.configurar(repository, servicio);       // enviamos datos al formulario

            Stage ventana = new Stage();
            ventana.setTitle(servicio == null ? "Nuevo servicio" : "Editar " + servicio.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.getIcons().add(new Image(
                    getClass().getResourceAsStream("/cl/navajas/barbershop/view/img/pole.png")));
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            String guardado = formulario.getCodigoGuardado();  // recibimos el resultado
            if (guardado != null) {
                refrescar();
                tabla.getSelectionModel().select(repository.buscarPorCodigo(guardado));
                lblMensaje.setText("Servicio " + guardado + " guardado.");
            }
        } catch (IOException e) {
            Mensajes.error("No se pudo abrir el formulario.");
        } catch (PersistenciaException e) {
            Mensajes.error(e.getMessage());
        }
    }

    @FXML
    private void avanzarEstado() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        String siguiente = EstadoServicio.siguiente(seleccionado.getEstado());
        if (siguiente.equals(EstadoServicio.COBRADO) && !Mensajes.confirmar(
                "¿Cobrar " + pesos(seleccionado.calcularMonto()) + "? Después no se podrá modificar.")) {
            return;
        }
        try {
            repository.avanzarEstado(seleccionado.getCodigo());
            refrescar();
            lblMensaje.setText(seleccionado.getCodigo() + " ahora está en " + siguiente + ".");
        } catch (IllegalStateException | IllegalArgumentException | PersistenciaException e) {
            Mensajes.error(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null || !Mensajes.confirmar("¿Eliminar el servicio " + seleccionado.getCodigo() + "?")) {
            return;
        }
        try {
            repository.eliminar(seleccionado.getCodigo());
            refrescar();
            lblMensaje.setText("Servicio " + seleccionado.getCodigo() + " eliminado.");
        } catch (IllegalStateException | IllegalArgumentException | PersistenciaException e) {
            Mensajes.error(e.getMessage());
        }
    }
}
