
package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.io.IOException;
import javafx.scene.layout.BorderPane;

import javafx.scene.layout.AnchorPane;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.control.MenuItem;
import javafx.scene.control.MenuButton;
import database.DatabaseQuery;
import java.sql.SQLException;
/**
 * FXML Controller class
 *
 * @author cristian
 */
public class ViewPrincipalController implements Initializable {

    /**
     * Initializes the controller class.
     */
    
    
    @FXML
    private BorderPane borderPane; // Contenedor principal

    @FXML
    private Label lblUsuario; // Etiqueta donde mostrarás el nombre de usuario

    @FXML private Label Estado_Caja;          // nuevo
    
    @FXML private MenuButton menuCaja;  // nuevo
    
    @FXML private Button btnProductos, btnClientes, btnVentas, btnReportes;
    
    @FXML private Button btnVerCaja, btnCerrarSesion;

    private boolean esAdmin = false;
    private String estadoCaja = "cerrada";   // "abierta" | "cerrada"
    
     // ---------- Handlers de los botones del menú (ya los tenías) ----------
    @FXML private void handleProductos() { cargarVista("/view/Productos.fxml"); }
    @FXML private void handleClientes()  { cargarVista("/view/Clientes.fxml"); }
    @FXML private void handleVentas()    { cargarVista("/view/Ventas.fxml"); }
    @FXML private void handleReportes()  { cargarVista("/view/Reportes.fxml"); }
    @FXML private void handleVerCaja()   { cargarVista("/view/Caja.fxml"); }

    // ---------- Handlers del SplitMenuButton ----------
    @FXML
    private void handleAbrirCaja() {
        setEstado("abierta");
    }

    @FXML
    private void handleCerrarCaja() {
        setEstado("cerrada");
    }

    @FXML
    private void handleVerMovimientos() {
        // opcional: cargar una vista de movimientos
        // cargarVista("/view/MovimientosCaja.fxml");
    }

   

    // ---------- Lógica central ----------
    private void setEstado(String nuevo) {
        estadoCaja = nuevo;
        try {
            DatabaseQuery.setEstadoCaja(estadoCaja);   // persiste en la tabla
        } catch (SQLException e) {
            e.printStackTrace();
        }
        aplicarEstado();
    }

    /** Muestra/oculta el fxml en el BorderPane, el label y los botones. */
    private void aplicarEstado() {
        boolean abierta = estadoCaja.equals("abierta");

        // 1) El fxml en el BorderPane según el MenuItem usado
        if (abierta) {
            cargarVista("/view/Caja.fxml");
        } else {
            borderPane.setCenter(null);
        }
            
        // 2) Label de estado
        Estado_Caja.setText (abierta ? "ABIERTA" : "CERRADA");

        // 3) Visibilidad de botones según reglas
        if (esAdmin) {
            // admin: todo visible, PERO si la caja está cerrada
            // btnVerCaja se oculta igual que el fxml
            btnProductos.setVisible(true);
            btnClientes.setVisible(true);
            btnVentas.setVisible(true);
            btnReportes.setVisible(true);
            btnVerCaja.setVisible(abierta);
        } else {
            // no admin: solo Cerrar sesión
            btnProductos.setVisible(false);
            btnClientes.setVisible(false);
            btnVentas.setVisible(false);
            btnReportes.setVisible(false);
            btnVerCaja.setVisible(false);
            menuCaja.setVisible(false);
        }
        btnCerrarSesion.setVisible(true); // siempre visible
    }

    
    
    
   
    @FXML
    private void handleCerrarSesion() {
        // Volver al login
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ViewLogin.fxml"));
            Node root = loader.load();
            borderPane.getScene().setRoot((Parent) root); // me pide castear a parent
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método para cargar vistas en el centro
    private void cargarVista(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node vista = loader.load();
        
            borderPane.setCenter(vista);   // ← Esto debe estar
        
            System.out.println("✓ Vista cargada: " + fxmlPath);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("✗ Error cargando: " + fxmlPath);
        }  
    }
    
    
    
    // Método para recibir el nombre de usuario desde el login
    public void initData(String username) {
        lblUsuario.setText("Bienvenido, " + username);
        // Aquí puedes hacer lo que necesites con el username
        
        //aca otro codigo 
        try {
            esAdmin = DatabaseQuery.esAdmin(username);
            estadoCaja = DatabaseQuery.getEstadoCaja(); // estado persistido
        } catch (SQLException e) {
            e.printStackTrace();
        }
        aplicarEstado();
        
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        // Inicialización básica
    }
    
    
    
    
    
}