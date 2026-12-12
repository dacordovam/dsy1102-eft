package org.example.dsy1102eft.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.example.dsy1102eft.dao.ClienteDAOImpl;
import org.example.dsy1102eft.dao.DespachoDAOImp;
import org.example.dsy1102eft.dao.ProductoDAOImp;
import org.example.dsy1102eft.exception.PersistenciaException;
import org.example.dsy1102eft.exception.StockInsuficienteException;
import org.example.dsy1102eft.model.*;
import org.example.dsy1102eft.repository.ClienteRepository;
import org.example.dsy1102eft.repository.DespachoRepository;
import org.example.dsy1102eft.repository.ProductoRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private final ProductoRepository productoRepository = new ProductoRepository(new ProductoDAOImp());
    private final ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());
    private final DespachoRepository despachoRepository = new DespachoRepository(new DespachoDAOImp());

    @FXML private TabPane pestanas;
    @FXML private Tab tabProductos;
    @FXML private Tab tabClientes;
    @FXML private Tab tabDespachos;
    @FXML private Tab tabHistorial;

    // Productos e inventario
    @FXML private Label mensajeProductos;
    @FXML private TextField buscarProducto;
    @FXML private TableView<Producto> productos;
    @FXML private TableColumn<Producto, String> colProductoCodigo;
    @FXML private TableColumn<Producto, String> colProductoNombre;
    @FXML private TableColumn<Producto, String> colProductoTipo;
    @FXML private TableColumn<Producto, String> colProductoPrecioBase;
    @FXML private TableColumn<Producto, String> colProductoStock;
    @FXML private TableColumn<Producto, String> colProductoVolumen;

    @FXML private TextField codigo;
    @FXML private TextField nombre;
    @FXML private TextField precio;
    @FXML private TextField stock;
    @FXML private TextField volumen;
    @FXML private ComboBox<String> tipo;
    @FXML private TextField gasificacion;
    @FXML private TextField sabor;
    @FXML private TextField fruta;
    @FXML private CheckBox conservantes;
    @FXML private ComboBox<String> tipoAgua;
    @FXML private TextField origen;
    @FXML private Pane datosCarbonatada;
    @FXML private Pane datosNatural;
    @FXML private Pane datosAgua;
    @FXML private TextField produccion;
    @FXML private Button btnGuardar;

    private List<Producto> catalogo = List.of();
    private Producto productoEnEdicion;

    // Clientes
    @FXML private Label mensajeClientes;
    @FXML private TableView<Cliente> clientes;
    @FXML private TableColumn<Cliente, String> colClienteRut;
    @FXML private TableColumn<Cliente, String> colClienteNombre;
    @FXML private TableColumn<Cliente, String> colClienteDireccion;
    @FXML private TableColumn<Cliente, String> colClienteTelefono;

    @FXML private TextField rut;
    @FXML private TextField nombreCliente;
    @FXML private TextField direccion;
    @FXML private TextField telefono;
    @FXML private Button guardar;
    private Cliente clienteEnEdicion;

    // Despachos
    @FXML private Label mensajeDespachos;
    @FXML private TableView<Despacho> despachos;
    @FXML private TableColumn<Despacho, String> colDespachoNumero;
    @FXML private TableColumn<Despacho, String> colDespachoFecha;
    @FXML private TableColumn<Despacho, String> colDespachoCliente;
    @FXML private TableColumn<Despacho, String> colDespachoEstado;
    @FXML private TableColumn<Despacho, String> colDespachoUnidades;
    @FXML private TableColumn<Despacho, String> colDespachoTotal;
    @FXML private TableView<DetalleDespacho> detalles;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoCodigo;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoProducto;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoCantidad;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoPrecioUnitario;
    @FXML private TableColumn<DetalleDespacho, String> colDetalleDespachoSubtotal;
    @FXML private TextField numero;
    @FXML private DatePicker fecha;
    @FXML private ComboBox<String> rutCliente;
    @FXML private ComboBox<String> codigoProducto;
    @FXML private TextField cantidad;

    // Historial
    @FXML private Label mensajeHistorial;
    @FXML private TableView<Despacho> historial;
    @FXML private TableColumn<Despacho, String> colHistorialNumero;
    @FXML private TableColumn<Despacho, String> colHistorialFecha;
    @FXML private TableColumn<Despacho, String> colHistorialCliente;
    @FXML private TableColumn<Despacho, String> colHistorialEstado;
    @FXML private TableColumn<Despacho, String> colHistorialUnidades;
    @FXML private TableColumn<Despacho, String> colHistorialTotal;

    @FXML
    private void initialize() {
        configurarProductos();
        configurarClientes();
        configurarDespachos();
        configurarHistorial();

        pestanas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual == tabProductos) {
                actualizarProductos();
            } else if (actual == tabClientes) {
                actualizarClientes();
            } else if (actual == tabDespachos) {
                actualizarDespachos();
            } else if (actual == tabHistorial) {
                actualizarHistorial();
            }
        });

        actualizarProductos();
    }

    // Productos e inventario
    private void configurarProductos() {
        colProductoCodigo.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getCodigo())));
        colProductoNombre.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getNombre())));
        colProductoTipo.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(categoria(celda.getValue()))));
        colProductoPrecioBase.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf("$ " + celda.getValue().getPrecioUnitario())));
        colProductoStock.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getStock())));
        colProductoVolumen.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getVolumenMl())));

        tipo.getItems().addAll("Carbonatada", "Natural", "Agua");
        tipoAgua.getItems().addAll("purificada", "mineral", "saborizada");
        tipo.setPromptText("Seleccionar tipo");
        tipoAgua.setPromptText("Seleccionar tipo de agua");
        tipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
        buscarProducto.textProperty().addListener((obs, anterior, actual) -> filtrarProductos());
    }

    private void cargarProductos() throws PersistenciaException {
        catalogo = productoRepository.listarProductos();
        filtrarProductos();
    }

    private void filtrarProductos() {
        String busqueda = buscarProducto.getText().trim().toLowerCase(Locale.ROOT);
        productos.getItems().clear();
        for (Producto producto : catalogo) {
            if (producto.getCodigo().toLowerCase(Locale.ROOT).contains(busqueda)
                    || producto.getNombre().toLowerCase(Locale.ROOT).contains(busqueda)) {
                productos.getItems().add(producto);
            }
        }
    }

    @FXML
    private void guardarProducto() {
        try {
            Producto producto = leerFormulario();
            if (productoEnEdicion == null) {
                productoRepository.registrarProducto(producto);
                mostrarResultadoProductos("Producto registrado.");
            } else {
                productoRepository.actualizarProducto(producto);
                mostrarResultadoProductos("Producto actualizado.");
            }
            limpiarProducto();
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeProductos, e.getMessage(), false);
        }
    }

    @FXML
    private void editarProducto() {
        Producto anterior = productos.getSelectionModel().getSelectedItem();
        if (anterior == null) {
            mostrarAviso(mensajeProductos, "Selecciona un producto para editar.", false);
            return;
        }
        productoEnEdicion = anterior;
        codigo.setText(anterior.getCodigo());
        codigo.setEditable(false);
        nombre.setText(anterior.getNombre());
        precio.setText(Double.toString(anterior.getPrecioUnitario()));
        stock.setText(Integer.toString(anterior.getStock()));
        stock.setEditable(false);
        volumen.setText(Integer.toString(anterior.getVolumenMl()));
        tipo.setValue(categoria(anterior));
        if (anterior instanceof BebidaCarbonatada) {
            BebidaCarbonatada bebida = (BebidaCarbonatada) anterior;
            gasificacion.setText(Double.toString(bebida.getNivelGasificacion()));
            sabor.setText(bebida.getSabor());
        } else if (anterior instanceof BebidaNatural) {
            BebidaNatural bebida = (BebidaNatural) anterior;
            fruta.setText(Double.toString(bebida.getPorcentajeFruta()));
            conservantes.setSelected(bebida.isContieneConservantes());
        } else if (anterior instanceof AguaEmbotellada) {
            AguaEmbotellada agua = (AguaEmbotellada) anterior;
            tipoAgua.setValue(agua.getTipoAgua());
            origen.setText(agua.getOrigen());
        }
        btnGuardar.setText("Guardar cambios");
    }

    @FXML
    private void limpiarProducto() {
        productoEnEdicion = null;
        codigo.setEditable(true);
        stock.setEditable(true);
        codigo.clear();
        nombre.clear();
        precio.clear();
        stock.setText("0");
        volumen.clear();
        gasificacion.clear();
        sabor.clear();
        fruta.clear();
        origen.clear();
        conservantes.setSelected(false);
        tipo.setValue(null);
        tipoAgua.setValue(null);
        btnGuardar.setText("Registrar");
    }

    @FXML
    private void eliminarProducto() {
        Producto producto = productos.getSelectionModel().getSelectedItem();
        if (producto == null) {
            mostrarAviso(mensajeProductos, "Selecciona un producto para eliminar.", false);
            return;
        }
        if (confirmar(mensajeProductos, "¿Eliminar " + producto.getNombre() + "?")) {
            try {
                productoRepository.eliminarProducto(producto.getCodigo());
                limpiarProducto();
                mostrarResultadoProductos("Producto eliminado.");
            } catch (PersistenciaException | RuntimeException e) {
                mostrarAviso(mensajeProductos, e.getMessage(), false);
            }
        }
    }

    @FXML
    private void registrarProduccion() {
        Producto producto = productos.getSelectionModel().getSelectedItem();
        if (producto == null) {
            mostrarAviso(mensajeProductos, "Selecciona un producto para registrar su producción.", false);
            return;
        }
        try {
            productoRepository.ingresarProduccion(producto.getCodigo(), entero(produccion, "unidades"));
            produccion.clear();
            mostrarResultadoProductos("Producción registrada.");
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeProductos, e.getMessage(), false);
        }
    }

    private Producto leerFormulario() {
        String categoriaSeleccionada = elegido(tipo, "tipo de producto");
        String cod = codigo.getText();
        String nom = nombre.getText();
        double base = decimal(precio, "precio");
        int existencias = entero(stock, "stock");
        int mililitros = entero(volumen, "volumen");

        if (cod.trim().isEmpty()){
            throw new IllegalArgumentException("No se puede ingresar un codigo vacío");
        }
        if ((Double.parseDouble(precio.getText())) > 10000) {
            throw new IllegalArgumentException("El precio del producto no puede exceder los $10.000");
        }

        if ("Carbonatada".equals(categoriaSeleccionada)) {
            return new BebidaCarbonatada(cod, nom, base, existencias, mililitros,
                    decimal(gasificacion, "gasificación"), sabor.getText());
        } else if ("Natural".equals(categoriaSeleccionada)) {
            return new BebidaNatural(cod, nom, base, existencias, mililitros,
                    decimal(fruta, "porcentaje de fruta"), conservantes.isSelected());
        }
        return new AguaEmbotellada(cod, nom, base, existencias, mililitros,
                elegido(tipoAgua, "tipo de agua"), origen.getText());
    }

    private double decimal(TextField campo, String nombreCampo) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa un número para " + nombreCampo + ".");
        }
    }

    private void actualizarCamposPorTipo() {
        mostrar(datosCarbonatada, "Carbonatada".equals(tipo.getValue()));
        mostrar(datosNatural, "Natural".equals(tipo.getValue()));
        mostrar(datosAgua, "Agua".equals(tipo.getValue()));
    }

    private void mostrar(Pane panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    static String categoria(Producto p) {
        if (p instanceof BebidaCarbonatada) return "Carbonatada";
        if (p instanceof BebidaNatural) return "Natural";
        return "Agua";
    }

    @FXML
    private void actualizarProductos() {
        try {
            cargarProductos();
            mensajeProductos.setText("");
        } catch (PersistenciaException e) {
            mostrarAviso(mensajeProductos, e.getMessage() + " Comprueba la conexión y el script SQL.", false);
        }
    }

    private void mostrarResultadoProductos(String mensaje) {
        actualizarProductos();
        if (mensajeProductos.getText().isEmpty()) {
            mostrarAviso(mensajeProductos, mensaje, true);
        }
    }

    // Clientes
    private void configurarClientes() {
        colClienteRut.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getRut())));
        colClienteNombre.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getNombre())));
        colClienteDireccion.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getDireccion())));
        colClienteTelefono.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getTelefono())));

    }

    private void cargarClientes() throws PersistenciaException {
        clientes.getItems().setAll(clienteRepository.listar());
    }

    @FXML
    private void guardarCliente() {
        Cliente cliente = new Cliente(rut.getText(), nombreCliente.getText(), direccion.getText(), telefono.getText());
        try {
            if (clienteEnEdicion == null) {
                clienteRepository.registrar(cliente);
                mostrarResultadoClientes("Cliente registrado.");
            } else {
                clienteRepository.actualizar(cliente);
                mostrarResultadoClientes("Cliente actualizado.");
            }
            limpiarCliente();
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeClientes, e.getMessage(), false);
        }
    }

    @FXML
    private void editarCliente() {
        Cliente cliente = clientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            mostrarAviso(mensajeClientes, "Selecciona un cliente para editar.", false);
            return;
        }
        clienteEnEdicion = cliente;
        rut.setText(cliente.getRut());
        rut.setEditable(false);
        nombreCliente.setText(cliente.getNombre());
        direccion.setText(cliente.getDireccion());
        telefono.setText(cliente.getTelefono());
        guardar.setText("Guardar cambios");
    }

    @FXML
    private void limpiarCliente() {
        clienteEnEdicion = null;
        rut.setEditable(true);
        rut.clear();
        nombreCliente.clear();
        direccion.clear();
        telefono.clear();
        guardar.setText("Registrar");
    }

    @FXML
    private void eliminarCliente() {
        Cliente cliente = clientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            mostrarAviso(mensajeClientes, "Selecciona un cliente para eliminar.", false);
            return;
        }
        if (confirmar(mensajeClientes, "¿Eliminar a " + cliente.getNombre() + "?")) {
            try {
                clienteRepository.eliminar(cliente.getRut());
                limpiarCliente();
                mostrarResultadoClientes("Cliente eliminado.");
            } catch (PersistenciaException e) {
                mostrarAviso(mensajeClientes, e.getMessage(), false);
            }
        }
    }

    @FXML
    private void actualizarClientes() {
        try {
            cargarClientes();
            mensajeClientes.setText("");
        } catch (PersistenciaException e) {
            mostrarAviso(mensajeClientes, e.getMessage() + " Comprueba la conexión y el script SQL.", false);
        }
    }

    private void mostrarResultadoClientes(String mensaje) {
        actualizarClientes();
        if (mensajeClientes.getText().isEmpty()) {
            mostrarAviso(mensajeClientes, mensaje, true);
        }
    }

    // Despachos
    private void configurarDespachos() {
        colDespachoNumero.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getNumeroDespacho())));
        colDespachoFecha.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getFecha())));
        colDespachoCliente.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getCliente().getNombre())));
        colDespachoEstado.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getEstado())));
        colDespachoUnidades.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().calcularTotalUnidades())));
        colDespachoTotal.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf("$ " + celda.getValue().calcularTotal())));

        colDetalleDespachoCodigo.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getProducto().getCodigo())));
        colDetalleDespachoProducto.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getProducto().getNombre())));
        colDetalleDespachoCantidad.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getCantidad())));
        colDetalleDespachoPrecioUnitario.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf("$ " + celda.getValue().getPrecioUnitario())));
        colDetalleDespachoSubtotal.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf("$ " + celda.getValue().calcularSubtotal())));
        despachos.getSelectionModel().selectedItemProperty().addListener((obs, antes, actual) ->
                detalles.getItems().setAll(actual == null ? List.of() : actual.getDetalles()));
        fecha.setValue(LocalDate.now());
    }

    private void cargarDespachos() throws PersistenciaException {
        Despacho seleccionado = despachos.getSelectionModel().getSelectedItem();
        List<String> clientes = new ArrayList<>();
        for (Cliente cliente : clienteRepository.listar()) {
            clientes.add(cliente.getRut());
        }
        List<String> productos = new ArrayList<>();
        for (Producto producto : productoRepository.listarProductos()) {
            productos.add(producto.getCodigo());
        }
        rutCliente.getItems().setAll(clientes);
        codigoProducto.getItems().setAll(productos);
        List<Despacho> pendientes = new ArrayList<>();
        for (Despacho despacho : despachoRepository.listar()) {
            if (despacho.getEstado() == EstadoDespacho.PENDIENTE) {
                pendientes.add(despacho);
            }
        }
        despachos.getItems().setAll(pendientes);
        if (seleccionado != null) {
            for (Despacho despacho : pendientes) {
                if (despacho.getNumeroDespacho().equals(seleccionado.getNumeroDespacho())) {
                    despachos.getSelectionModel().select(despacho);
                    break;
                }
            }
        }
    }

    @FXML
    private void crearDespacho() {
        try {
            despachoRepository.crear(numero.getText(), fecha.getValue(), elegido(rutCliente, "cliente"));
            mostrarResultadoDespachos("Despacho creado. Selecciónalo para agregar sus productos.");
            numero.clear();
            codigoProducto.setValue(null);
            cantidad.setText("1");
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeDespachos, e.getMessage(), false);
        }
    }

    @FXML
    private void agregarDetalle() {
        try {
            Despacho despacho = despachoSeleccionado();
            despachoRepository.agregarDetalle(despacho.getNumeroDespacho(), elegido(codigoProducto, "producto"),
                    entero(cantidad, "unidades"));
            mostrarResultadoDespachos("Producto agregado al despacho.");
            codigoProducto.setValue(null);
            cantidad.setText("1");
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeDespachos, e.getMessage(), false);
        }
    }

    @FXML
    private void quitarDetalle() {
        try {
            Despacho despacho = despachoSeleccionado();
            DetalleDespacho detalle = detalles.getSelectionModel().getSelectedItem();
            if (detalle == null) {
                throw new IllegalArgumentException("Selecciona el detalle que quieres quitar.");
            }
            despachoRepository.quitarDetalle(despacho.getNumeroDespacho(), detalle.getProducto().getCodigo());
            mostrarResultadoDespachos("Producto quitado del despacho.");
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeDespachos, e.getMessage(), false);
        }
    }

    @FXML
    private void confirmarDespacho() {
        try {
            Despacho despacho = despachoSeleccionado();
            if (confirmar(mensajeDespachos, "¿Confirmar el despacho " + despacho.getNumeroDespacho() + "?")) {
                despachoRepository.confirmar(despacho.getNumeroDespacho());
                mostrarResultadoDespachos("Despacho confirmado. El inventario está actualizado.");
                codigoProducto.setValue(null);
                cantidad.setText("1");
            }
        } catch (PersistenciaException | StockInsuficienteException | RuntimeException e) {
            mostrarAviso(mensajeDespachos, e.getMessage(), false);
        }
    }

    @FXML
    private void cancelarDespacho() {
        try {
            Despacho despacho = despachoSeleccionado();
            if (confirmar(mensajeDespachos, "¿Cancelar el despacho " + despacho.getNumeroDespacho() + "?")) {
                despachoRepository.cancelar(despacho.getNumeroDespacho());
                mostrarResultadoDespachos("Despacho cancelado.");
                numero.clear();
                codigoProducto.setValue(null);
                cantidad.setText("1");
            }
        } catch (PersistenciaException | RuntimeException e) {
            mostrarAviso(mensajeDespachos, e.getMessage(), false);
        }
    }

    private Despacho despachoSeleccionado() {
        Despacho despacho = despachos.getSelectionModel().getSelectedItem();
        if (despacho == null) {
            throw new IllegalArgumentException("Selecciona un despacho pendiente.");
        }
        return despacho;
    }

    private String elegido(ComboBox<String> campo, String nombre) {
        String valor = campo.getValue();
        if (valor == null) {
            throw new IllegalArgumentException("Selecciona un " + nombre + ".");
        }
        return valor;
    }

    @FXML
    private void actualizarDespachos() {
        try {
            cargarDespachos();
            mensajeDespachos.setText("");
        } catch (PersistenciaException e) {
            mostrarAviso(mensajeDespachos, e.getMessage() + " Comprueba la conexión y el script SQL.", false);
        }
    }

    private void mostrarResultadoDespachos(String mensaje) {
        actualizarDespachos();
        if (mensajeDespachos.getText().isEmpty()) {
            mostrarAviso(mensajeDespachos, mensaje, true);
        }
    }
    private void mostrarAviso(Label etiqueta, String mensaje, boolean correcto) {
        etiqueta.setStyle(correcto ? "-fx-text-fill: #146C2E;" : "-fx-text-fill: #B00020;");
        etiqueta.setText(mensaje);
    }
    // Historial
    private void configurarHistorial() {
        colHistorialNumero.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getNumeroDespacho())));
        colHistorialFecha.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getFecha())));
        colHistorialCliente.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getCliente().getNombre())));
        colHistorialEstado.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().getEstado())));
        colHistorialUnidades.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().calcularTotalUnidades())));
        colHistorialTotal.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf("$ " + celda.getValue().calcularTotal())));

    }

    private void cargarHistorial() throws PersistenciaException {
        historial.getItems().setAll(despachoRepository.listar());
    }

    @FXML
    private void verDetalle() {
        Despacho despacho = historial.getSelectionModel().getSelectedItem();
        if (despacho == null) {
            mostrarAviso(mensajeHistorial, "Selecciona un despacho para ver su detalle.", false);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/org/example/dsy1102eft/view/detalle-despacho.fxml"));
            Scene escena = new Scene(loader.load());
            DetalleDespachoController controlador = loader.getController();
            controlador.mostrarDespacho(despacho);

            Stage ventana = new Stage();
            ventana.initOwner(mensajeHistorial.getScene().getWindow());
            ventana.setTitle("Detalle del despacho " + despacho.getNumeroDespacho());
            ventana.setScene(escena);
            ventana.show();
        } catch (IOException e) {
            mostrarAviso(mensajeHistorial, "No se pudo abrir el detalle del despacho.", false);
        }
    }

    @FXML
    private void actualizarHistorial() {
        try {
            cargarHistorial();
            mensajeHistorial.setText("");
        } catch (PersistenciaException e) {
            mostrarAviso(mensajeHistorial, e.getMessage() + " Comprueba la conexión y el script SQL.", false);
        }
    }

    private int entero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa un número entero para " + nombre + ".");
        }
    }

    private boolean confirmar(Label mensajeVista, String mensaje) {
        Alert aviso = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        aviso.initOwner(mensajeVista.getScene().getWindow());
        return aviso.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}