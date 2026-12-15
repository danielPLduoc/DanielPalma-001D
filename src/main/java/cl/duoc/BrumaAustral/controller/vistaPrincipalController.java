package cl.duoc.BrumaAustral.controller;
import cl.duoc.BrumaAustral.*;
import cl.duoc.BrumaAustral.dao.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static cl.duoc.BrumaAustral.model.Cliente.limpiarRut;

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
    @FXML private TableColumn<Pedido, String> colTotal;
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
    private String tipoSeleccionado = "grano";           // "grano", "molido", "capsula"
    private Cliente clienteSeleccionado = null;         // lo llenara buscarCliente
    private final ObservableList<Cafe> cafesPedido = FXCollections.observableArrayList();
    private final ObservableList<Pedido> pedidosTabla = FXCollections.observableArrayList();
    private Pedido pedidoEnEdicion = null;
    private Cafe cafeEnEdicion = null;            // el café elegido en la lista
    private String tipoEdicion = "grano";
    private final ObservableList<Cafe> cafesEdicion = FXCollections.observableArrayList();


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

        // manejo de la tabla
        tblPedidos.setItems(pedidosTabla);

        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigoPedido()));
        colRutCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().getRut()));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colTotal.setCellValueFactory(fila -> new SimpleStringProperty(String.format("$%,d", fila.getValue().valorTotal())));
        btnEditarPedido.setDisable(true);
        tblPedidos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> actualizarPanelAcciones(seleccionado));
        prepararFormularioCafe("grano");
        lvCafesEdiciones.setItems(cafesEdicion);

        lvCafesEdiciones.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarCafeEnFormulario(seleccionado);
                    }
                });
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
        cargarPedidos();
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
        nuevoCafeEdicion("grano");
    }

    @FXML
    public void seleccionEditMolido(ActionEvent actionEvent) {
        nuevoCafeEdicion("molido");
    }

    @FXML
    public void seleccionEditCapsula(ActionEvent actionEvent) {
    nuevoCafeEdicion("capsula");
    }

    @FXML
    public void modificarOAgregar(ActionEvent actionEvent) {
        if (pedidoEnEdicion == null) {
            mostrarMensaje("Seleccione un pedido y pulse Editar pedido seleccionado");
            return;
        }
        String mensaje;
        try {
            String nombre = txtEditarNombre.getText().trim();
            String intensidadTexto = txtEditarIntensidad.getText().trim();
            String cantidadTexto = txtEditarCantidad.getText().trim();
            String origen = cmbEditarOrigen.getValue();
            String opcion = cmbEditarOpcion.getValue();

            if (nombre.isEmpty() || intensidadTexto.isEmpty() || cantidadTexto.isEmpty()
                    || origen == null || opcion == null) {
                mostrarMensaje("Complete todos los campos del cafe");
                return;
            }
            int intensidad = Integer.parseInt(intensidadTexto);
            int cantidad = Integer.parseInt(cantidadTexto);

            Cafe nuevo = crearCafe(tipoEdicion, nombre, origen, intensidad, cantidad, opcion);

            List<Cafe> nuevaLista = new ArrayList<>(cafesEdicion);
            boolean modifica = (cafeEnEdicion != null);
            if (modifica) {
                nuevaLista.set(nuevaLista.indexOf(cafeEnEdicion), nuevo);
            } else {
                nuevaLista.add(nuevo);
            }

            repository.actualizarCafes(pedidoEnEdicion, nuevaLista);

            cafesEdicion.setAll(pedidoEnEdicion.getListCafe());
            cerrarFormularioEdicion();
            mensaje = (modifica ? "Cafe modificado" : "Cafe agregado")
                    + ". Nuevo total del pedido: $" + String.format("%,d", pedidoEnEdicion.valorTotal());
        } catch (NumberFormatException e) {
            mostrarMensaje("La intensidad y la cantidad deben ser numeros enteros");
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarMensaje(e.getMessage());
            return;
        } catch (SQLException e) {
            String error = "Error de base de datos: " + e.getMessage();
            cargarPedidos();
            cerrarEdicion();
            mostrarMensaje(error);
            return;
        }
        tblPedidos.refresh();
        mostrarMensaje(mensaje);
    }

    @FXML
    public void volverEdicion(ActionEvent actionEvent) {
        cerrarFormularioEdicion();
    }
    @FXML
    public void eliminarCafe(ActionEvent actionEvent) {
        if (pedidoEnEdicion == null) {
            mostrarMensaje("Seleccione un pedido y pulse Editar pedido seleccionado");
            return;
        }
        Cafe seleccionado = lvCafesEdiciones.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un cafe de la lista");
            return;
        }

        List<Cafe> restantes = new ArrayList<>(cafesEdicion);
        restantes.remove(seleccionado);

        boolean eliminaPedido = restantes.isEmpty();
        if (eliminaPedido) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Eliminar cafe");
            confirmacion.setHeaderText(null);
            confirmacion.setContentText("¿Esta seguro de eliminar el unico cafe del pedido? Si lo hace, tambien se eliminara el pedido "
                    + pedidoEnEdicion.getCodigoPedido() + ".");
            Optional<ButtonType> respuesta = confirmacion.showAndWait();
            if (!respuesta.isPresent() || respuesta.get() != ButtonType.OK) {
                return;     // rechazado: no se cambia nada
            }
        }

        String codigo = pedidoEnEdicion.getCodigoPedido();
        String mensaje;
        try {
            if (eliminaPedido) {
                repository.eliminarPedido(pedidoEnEdicion);
                cargarPedidos();
                cerrarEdicion();
                mensaje = "Pedido " + codigo + " eliminado";
            } else {
                repository.actualizarCafes(pedidoEnEdicion, restantes);
                cafesEdicion.setAll(pedidoEnEdicion.getListCafe());
                cerrarFormularioEdicion();
                tblPedidos.refresh();
                mensaje = "Cafe eliminado. Nuevo total: $" + String.format("%,d", pedidoEnEdicion.valorTotal());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mensaje = e.getMessage();
        } catch (SQLException e) {
            mensaje = "Error de base de datos: " + e.getMessage();
            cargarPedidos();
            cerrarEdicion();
        }
        mostrarMensaje(mensaje);
    }
    @FXML
    public void cancelarEdicion(ActionEvent actionEvent) {
        cerrarEdicion();
    }

    @FXML
    public void volverMenuGestion(ActionEvent actionEvent) {
        cerrarEdicion();
        tblPedidos.getSelectionModel().clearSelection();
        mostrarPantalla(paneMenu);
    }
    @FXML
    public void avanzarPedido(ActionEvent actionEvent) {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrarMensaje("Seleccione un pedido de la tabla");
            return;
        }
        String codigo = pedido.getCodigoPedido();
        String mensaje;
        try {
            repository.avanzarEstado(pedido);
            mensaje = "Pedido " + codigo + " ahora esta en estado: " + pedido.getEstado();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mensaje = e.getMessage();
        } catch (SQLException e) {
            mensaje = "Error de base de datos: " + e.getMessage();
        }
        cargarPedidos();
        seleccionarPedido(codigo);
        mostrarMensaje(mensaje);
    }

    @FXML
    public void eliminarPedido(ActionEvent actionEvent) {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrarMensaje("Seleccione un pedido de la tabla");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar pedido");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el pedido " + pedido.getCodigoPedido()
                + "? Esta accion no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (!respuesta.isPresent() || respuesta.get() != ButtonType.OK) {
            return;
        }

        String codigo = pedido.getCodigoPedido();
        String mensaje;
        try {
            repository.eliminarPedido(pedido);
            mensaje = "Pedido " + codigo + " eliminado";
        } catch (IllegalArgumentException | IllegalStateException e) {
            mensaje = e.getMessage();
        } catch (SQLException e) {
            mensaje = "Error de base de datos: " + e.getMessage();
        }
        cargarPedidos();
        seleccionarPedido(codigo);
        mostrarMensaje(mensaje);
    }

    @FXML
    public void editarPedido(ActionEvent actionEvent) {
        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            mostrarMensaje("Seleccione un pedido de la tabla");
            return;
        }
        if (!pedido.esModificable()) {
            mostrarMensaje("El pedido " + pedido.getCodigoPedido() + " esta Entregado y no se puede editar");
            return;
        }
        pedidoEnEdicion = pedido;
        cafeEnEdicion = null;
        cafesEdicion.setAll(pedido.getListCafe());
        tblPedidos.setDisable(true);          // evita cambiar de pedido mientras se edita
        paneAcciones.setVisible(false);
        btnEditarPedido.setDisable(true);
        paneSeleccionCafe.setVisible(true);
        hboxTipoEdicion.setVisible(true);
        hboxDeEdicion.setVisible(false);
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

    //funcion para la tabla de pedidos
    private void cargarPedidos() {
        try {
            pedidosTabla.setAll(repository.listarPedidos());
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }
    private void actualizarPanelAcciones(Pedido pedido) {
        if (pedido == null) {
            paneAcciones.setVisible(false);
            btnEditarPedido.setDisable(true);
        } else {
            paneAcciones.setVisible(true);
            lblPedidoSeleccionado.setText("Pedido seleccionado: " + pedido.getCodigoPedido());
            boolean modificable = pedido.esModificable();
            btnEditarPedido.setDisable(!modificable);
            btnAvanzarEstado.setDisable(!modificable);
            btnEliminarPedido.setDisable(!modificable);
        }
    }
    private void seleccionarPedido(String codigo) {
        for (Pedido p : pedidosTabla) {
            if (p.getCodigoPedido().equals(codigo)) {
                tblPedidos.getSelectionModel().select(p);
                return;
            }
        }
    }
    private void limpiarFormularioEdicion() {
        txtEditarNombre.clear();
        txtEditarIntensidad.clear();
        txtEditarCantidad.clear();
        cmbEditarOrigen.setValue(null);
        cmbEditarOpcion.setValue(null);
    }

    private void cerrarEdicion() {
        pedidoEnEdicion = null;
        cafeEnEdicion = null;
        cafesEdicion.clear();
        limpiarFormularioEdicion();
        paneSeleccionCafe.setVisible(false);
        hboxTipoEdicion.setVisible(false);
        hboxDeEdicion.setVisible(false);
        tblPedidos.setDisable(false);
        actualizarPanelAcciones(tblPedidos.getSelectionModel().getSelectedItem());
    }
    private void prepararFormularioEdicion(String tipo) {
        tipoEdicion = tipo;
        cmbEditarOpcion.getItems().clear();
        if (tipo.equals("grano")) {
            txtEditarCantidad.setPromptText("Peso en gramos");
            cmbEditarOpcion.setPromptText("Nivel de tueste");
            cmbEditarOpcion.getItems().addAll(CafeGrano.TIPOSTUESTE);
        } else if (tipo.equals("molido")) {
            txtEditarCantidad.setPromptText("Cantidad de bolsas");
            cmbEditarOpcion.setPromptText("Tipo de molienda");
            cmbEditarOpcion.getItems().addAll(CafeMolido.TIPOSMOLIDO);
        } else {
            txtEditarCantidad.setPromptText("Cantidad de cajas");
            cmbEditarOpcion.setPromptText("Compatibilidad");
            cmbEditarOpcion.getItems().addAll(Capsula.TIPOSCAPSULA);
        }
        hboxDeEdicion.setVisible(true);
    }
    private void nuevoCafeEdicion(String tipo) {
        cafeEnEdicion = null;
        lvCafesEdiciones.getSelectionModel().clearSelection();
        limpiarFormularioEdicion();
        prepararFormularioEdicion(tipo);
    }
    private void cargarCafeEnFormulario(Cafe cafe) {
        cafeEnEdicion = cafe;
        if (cafe instanceof CafeGrano) {
            CafeGrano g = (CafeGrano) cafe;
            prepararFormularioEdicion("grano");
            txtEditarCantidad.setText(String.valueOf(g.getPesoEnGramos()));
            cmbEditarOpcion.setValue(g.getNivelTueste());
        } else if (cafe instanceof CafeMolido) {
            CafeMolido m = (CafeMolido) cafe;
            prepararFormularioEdicion("molido");
            txtEditarCantidad.setText(String.valueOf(m.getCantidadBolsas()));
            cmbEditarOpcion.setValue(m.getTipoMolienda());
        } else if (cafe instanceof Capsula) {
            Capsula c = (Capsula) cafe;
            prepararFormularioEdicion("capsula");
            txtEditarCantidad.setText(String.valueOf(c.getCantidadCapsulas()));
            cmbEditarOpcion.setValue(c.getCompatibilidad());
        }
        txtEditarNombre.setText(cafe.getNombreCafe());
        txtEditarIntensidad.setText(String.valueOf(cafe.getIntensidad()));
        cmbEditarOrigen.setValue(cafe.getOrigen());
    }
    private Cafe crearCafe(String tipo, String nombre, String origen, int intensidad, int cantidad, String opcion) {
        if (tipo.equals("grano")) {
            return new CafeGrano(nombre, origen, intensidad, opcion, cantidad);
        } else if (tipo.equals("molido")) {
            return new CafeMolido(nombre, origen, intensidad, cantidad, opcion);
        } else {
            return new Capsula(nombre, origen, intensidad, cantidad, opcion);
        }
    }
    private void cerrarFormularioEdicion() {
        cafeEnEdicion = null;
        lvCafesEdiciones.getSelectionModel().clearSelection();
        limpiarFormularioEdicion();
        hboxDeEdicion.setVisible(false);
    }
}
