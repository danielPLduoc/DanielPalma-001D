package cl.duoc.BrumaAustral.controller;

import javafx.application.Platform;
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

    // initisializar
    public void initialize() {
        // deshacer la opacidad 0 del FXML
        paneMenu.setOpacity(1.0);
        paneCrearPedido.setOpacity(1.0);
        paneCrearCliente.setOpacity(1.0);
        paneGestion.setOpacity(1.0);

        // partes de gestión que empiezan ocultas
        hboxTipoEdicion.setOpacity(1.0);
        hboxTipoEdicion.setVisible(false);
        hboxDeEdicion.setOpacity(1.0);
        hboxDeEdicion.setVisible(false);
        paneSeleccionCafe.setOpacity(1.0);
        paneSeleccionCafe.setVisible(false);
        lvCafesEdiciones.setOpacity(1.0);
        paneAcciones.setVisible(false);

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
    }
    @FXML
    public void seleccionarGrano(ActionEvent actionEvent) {
    }
    @FXML
    public void seleccionarMolido(ActionEvent actionEvent) {
    }
    @FXML
    public void seleccionarCapsula(ActionEvent actionEvent) {
    }
    @FXML
    public void agregarCafe(ActionEvent actionEvent) {
    }
    @FXML
    public void volverMenuPedido(ActionEvent actionEvent) {
        mostrarPantalla(paneMenu);
    }
    @FXML
    public void guardarPedido(ActionEvent actionEvent) {
    }
    // botones de crear cliente
    @FXML
    public void guardarCliente(ActionEvent actionEvent) {
    }
    @FXML
    public void volverMenuCliente(ActionEvent actionEvent) {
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
    public void seleccionEditCapsula(ActionEvent actionEvent) {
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



}
