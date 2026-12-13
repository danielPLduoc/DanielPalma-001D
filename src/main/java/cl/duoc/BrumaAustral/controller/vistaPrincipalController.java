package cl.duoc.BrumaAustral.controller;
import cl.duoc.BrumaAustral.*;
import cl.duoc.BrumaAustral.dao.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

// imports del modelo
import cl.duoc.BrumaAustral.model.*;
// imports adicionales
import javafx.scene.layout.Pane;

import java.sql.SQLException;

import static cl.duoc.BrumaAustral.model.Cliente.limpiarRut;
import static cl.duoc.BrumaAustral.model.Cliente.validarRut;

public class vistaPrincipalController {
    // menu principal
    @FXML private BorderPane paneMenu;
    @FXML private Button btnCrearPedido;
    @FXML private Button btnCrearCliente;
    @FXML private Button btnVerPedidos;
    @FXML private Button btnSalir;

    // menu Crear Pedidos
    @FXML private AnchorPane paneCrearPedido;
    @FXML private TextField txtCodigoPedido;
    @FXML private TextField txtRutClientePedido;
    @FXML private Button btnTipoGrano;
    @FXML private Button btnTipoMolido;
    @FXML private Button btnTipoCapsula;
    @FXML private TextField txtNombreCafe;
    @FXML private TextField txtIntensidad;
    @FXML private Label lblCampoCantidad;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbOrigen;
    @FXML private Label lblCampoOpcion;
    @FXML private ComboBox<String> cmbOpcion;
    @FXML private Button btnAgregarCafe;
    @FXML private Button btnVolverMenuPedido;
    @FXML private Button btnGuardarPedido;
    @FXML private ListView<Cafe> lvCafePedido;
    @FXML private TextArea txtAreaErrores;

    //menu Crear Cliente
    @FXML private AnchorPane paneCrearCliente;
    @FXML private Button btnGuardarCliente;
    @FXML private Button btnVolverMenuCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtCorreoCliente;

    //menu Gestio Pedidos
    @FXML private AnchorPane paneGestion;
    @FXML private TableView<Pedido> tblPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colRutCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Integer> colTotal;
    @FXML private Button btnEditarPedido;
    @FXML private Label lblPedidoSeleccionado;
    @FXML private HBox hboxTipoEdicion;
    @FXML private Button btnEditarGrano;
    @FXML private Button btnEditarMolido;
    @FXML private Button btnEditarCapsulas;
    @FXML private HBox hboxDeEdicion;
    @FXML private TextField txtEditarNombre;
    @FXML private TextField txtEditarIntensidad;
    @FXML private ComboBox<String> cmbEditarOrigen;
    @FXML private TextField txtEditarCantidad;
    @FXML private ComboBox<String> cmbEditarOpcion;
    @FXML private Button btnModificarOAgregar;
    @FXML private Button btnVolverEdicion;
    @FXML private Button btnEliminarGrano;
    @FXML private Button btnEliminarMolido;
    @FXML private Button btnEliminarCapsula;
    @FXML private AnchorPane paneSeleccionCafe;
    @FXML private ListView<Cafe> lvCafesEdiciones;
    @FXML private Button btnCancelarEdicion;
    @FXML private Button btnMenuGestion;
    @FXML private AnchorPane paneAcciones;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminarPedido;

    private final BrumaAustralRepository repository = new BrumaAustralRepository(new ClienteDaoMySql(), new PedidoDaoMySql());
    private String tipoSeleccionado = "grano";           // "grano", "molido" o "capsula"
    private Cliente clienteSeleccionado = null;         // lo llenará buscarCliente
    private final ObservableList<Cafe> cafesPedido = FXCollections.observableArrayList();

    // initisializar
    public void initialize() {
        // partes de gestion que empiezan ocultas
        // dejo solo visible el menu principal
        hboxTipoEdicion.setVisible(false);
        hboxDeEdicion.setVisible(false);
        paneSeleccionCafe.setVisible(false);
        paneAcciones.setVisible(false);
        txtAreaErrores.setEditable(false);
        cmbOrigen.getItems().addAll(Cafe.ORIGENES);
        cmbEditarOrigen.getItems().addAll(Cafe.ORIGENES);
        lvCafePedido.setItems(cafesPedido);
        prepararFormularioCafe("grano");
        mostrarPantalla(paneMenu);
    }

    private void mostrarPantalla(Pane pantalla) {
        paneMenu.setVisible(false);
        paneCrearPedido.setVisible(false);
        paneCrearCliente.setVisible(false);
        paneGestion.setVisible(false);
        pantalla.setVisible(true);
    }


    // metodos del menu principal
    @FXML
    public void irCrearPedido(ActionEvent actionEvent) {

        mostrarPantalla(paneCrearPedido);
    }

    @FXML
    public void irCrearCliente(ActionEvent actionEvent) {
        mostrarPantalla(paneCrearCliente);
    }

    @FXML
    public void irAVerPedidos(ActionEvent actionEvent) {

        mostrarPantalla(paneGestion);
    }

    @FXML
    public void salir(ActionEvent actionEvent) {

        Platform.exit();
    }



    //metodos de crear pedido
    @FXML
    public void buscarCliente(ActionEvent actionEvent) {
        limpiarMensaje();
        try {
            Cliente cliente = repository.buscarCliente(txtRutClientePedido.getText());
            mostrarMensaje("Cliente encontrado: " + cliente.getNombre());
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void seleccionarGrano(ActionEvent actionEvent) {
        prepararFormularioCafe("grano");
    }

    @FXML
    public void seleccionarMolido(ActionEvent actionEvent) {
        prepararFormularioCafe("molido");
    }

    @FXML
    public void seleccionarCapsula(ActionEvent actionEvent) {
        prepararFormularioCafe("capsula");
    }

    @FXML
    public void agregarCafe(ActionEvent actionEvent) {
        limpiarMensaje();
        try {
            String nombre = txtNombreCafe.getText().trim();
            String intensidadTexto = txtIntensidad.getText().trim();
            String cantidadTexto = txtCantidad.getText().trim();
            String origen = cmbOrigen.getValue();
            String opcion = cmbOpcion.getValue();

            if (nombre.isEmpty() || intensidadTexto.isEmpty() || cantidadTexto.isEmpty()
                    || origen == null || opcion == null) {
                mostrarMensaje("Complete todos los campos del cafe");
                return;
            }
            int intensidad = Integer.parseInt(intensidadTexto);
            int cantidad = Integer.parseInt(cantidadTexto);

            Cafe cafe;
            if (tipoSeleccionado.equals("grano")) {
                cafe = new CafeGrano(nombre, origen, intensidad, opcion, cantidad);
            } else if (tipoSeleccionado.equals("molido")) {
                cafe = new CafeMolido(nombre, origen, intensidad, cantidad, opcion);
            } else {
                cafe = new Capsula(nombre, origen, intensidad, cantidad, opcion);
            }

            cafesPedido.add(cafe);
            limpiarCamposCafe();
            mostrarMensaje("Cafe agregado. Total del pedido: $" + String.format("%,d", totalCafesPedido()));
        } catch (NumberFormatException e) {
            mostrarMensaje("La intensidad y la cantidad deben ser numeros enteros");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    public void volverMenuPedido(ActionEvent actionEvent) {

        mostrarPantalla(paneMenu);
    }

    @FXML
    public void guardarPedido(ActionEvent actionEvent) {
        limpiarMensaje();
        try {
            String codigo = txtCodigoPedido.getText().trim().toUpperCase();
            String rut = txtRutClientePedido.getText().trim();

            if (codigo.isEmpty() || rut.isEmpty()) {
                mostrarMensaje("Ingrese el codigo del pedido y el RUT del cliente");
                return;
            }
            if (cafesPedido.isEmpty()) {
                mostrarMensaje("Agregue al menos un cafe al pedido");
                return;
            }

            Cliente cliente = repository.buscarCliente(rut);
            Pedido pedido = new Pedido(codigo, cafesPedido, cliente);
            repository.registrarPedido(pedido);
            cliente.agregarPedido(pedido);

            int total = pedido.valorTotal();
            limpiarPantallaPedido();
            mostrarMensaje("Pedido " + codigo + " guardado. Total: $" + String.format("%,d", total));
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    // botones de crear cliente
    @FXML
    public void guardarCliente(ActionEvent actionEvent) {
        try {
            String nombre = txtNombreCliente.getText().trim();
            String rut = limpiarRut(txtRutCliente.getText());
            String telefonoTexto = txtTelefonoCliente.getText().trim();
            String correo = txtCorreoCliente.getText().trim();

            if (nombre.isEmpty() || rut.isEmpty() || telefonoTexto.isEmpty() || correo.isEmpty()) {
                mostrarMensaje("Complete todos los campos del cliente");
                return;
            }
            int telefono = Integer.parseInt(telefonoTexto);

            repository.registrarCliente(new Cliente(nombre, rut, telefono, correo));
            limpiarCamposCliente();
            mostrarMensaje("Cliente " + nombre + " guardado correctamente");
        } catch (NumberFormatException e) {
            mostrarMensaje("El telefono debe contener solo numeros");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void volverMenuCliente(ActionEvent actionEvent) {
        limpiarCamposCliente();
        mostrarPantalla(paneMenu);
    }

    // botones de editar pedido
    @FXML
    public void seleccionEditGrano(ActionEvent actionEvent) {
    }

    @FXML
    public void seleccionEditMolido(ActionEvent actionEvent) {
    }

    @FXML
    public void seleccionEditCapsula(ActionEvent actionEvent) {;
    }

    @FXML
    public void modificarOAgregar(ActionEvent actionEvent) {
    }

    @FXML
    public void volverEdicion(ActionEvent actionEvent) {
    }

    @FXML
    public void eliminarGrano(ActionEvent actionEvent) {
    }

    @FXML
    public void eliminarMolido(ActionEvent actionEvent) {
    }

    @FXML
    public void eliminarCapsula(ActionEvent actionEvent) {
    }

    @FXML
    public void cancelarEdicion(ActionEvent actionEvent) {
    }

    @FXML
    public void volverMenuGestion(ActionEvent actionEvent) {

        mostrarPantalla(paneMenu);
    }
    @FXML
    public void avanzarPedido(ActionEvent actionEvent) {
    }

    @FXML
    public void eliminarPedido(ActionEvent actionEvent) {
    }

    @FXML
    public void editarPedido(ActionEvent actionEvent) {
    }


    // metodos para mostrar los mensajes en la casilla de mensajes de la creacion de pedido
    private void mostrarMensaje(String mensaje) {
        txtAreaErrores.setText(mensaje);
    }

    private void limpiarMensaje() {
        txtAreaErrores.clear();
    }

    // metodo para mostrar alertas en las otras pantallaz
    // mas que nada por que no quedaba mucho espacio en las otras pantallas :p
    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Error encontrado");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    // metodos para cliente
    private void limpiarCamposCliente() {
        txtNombreCliente.clear();
        txtRutCliente.clear();
        txtTelefonoCliente.clear();
        txtCorreoCliente.clear();
    }

    // funcion para manejar la creacion de pedido
    // lo ajusto a el tipo grano,molido o capsula
    private void prepararFormularioCafe(String tipo) {
        tipoSeleccionado = tipo;
        txtCantidad.clear();
        cmbOpcion.getItems().clear();
        if (tipo.equals("grano")) {
            lblCampoCantidad.setText("Peso en gramos");
            lblCampoOpcion.setText("Nivel de tueste");
            cmbOpcion.getItems().addAll(CafeGrano.TIPOSTUESTE);
        } else if (tipo.equals("molido")) {
            lblCampoCantidad.setText("Cantidad de bolsas");
            lblCampoOpcion.setText("Tipo de molienda");
            cmbOpcion.getItems().addAll(CafeMolido.TIPOSMOLIDO);
        } else {
            lblCampoCantidad.setText("capsula");
            lblCampoOpcion.setText("Compatibilidad");
            cmbOpcion.getItems().addAll(Capsula.TIPOSCAPSULA);
        }
    }

    private void limpiarCamposCafe() {
        txtNombreCafe.clear();
        txtIntensidad.clear();
        txtCantidad.clear();
        cmbOrigen.setValue(null);
        cmbOpcion.setValue(null);
    }

    private int totalCafesPedido() {
        int total = 0;
        for (Cafe cafe : cafesPedido) {
            total += cafe.valorCalculado();
        }
        return total;
    }

    private void limpiarPantallaPedido() {
        txtCodigoPedido.clear();
        txtRutClientePedido.clear();
        limpiarCamposCafe();
        cafesPedido.clear();
        prepararFormularioCafe("grano");
        limpiarMensaje();
    }
}
