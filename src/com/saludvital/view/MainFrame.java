package com.saludvital.view;

import com.saludvital.util.ResourceManager;
import com.saludvital.view.panels.AdminPanel;
import com.saludvital.view.panels.DoctorPanel;
import com.saludvital.view.panels.LoginPanel;
import com.saludvital.view.panels.ReceptionPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class MainFrame extends JFrame {

    public static final String LOGIN_VIEW = "LOGIN";
    public static final String RECEPTION_VIEW = "RECEPTION";
    public static final String DOCTOR_VIEW = "DOCTOR";
    public static final String ADMIN_VIEW = "ADMIN";

    private CardLayout cardLayout;
    private JPanel container;
    private LoginPanel loginPanel;
    private ReceptionPanel receptionPanel;
    private DoctorPanel doctorPanel;
    private AdminPanel adminPanel;
    private JPanel topBar;
    private JPanel panelExit;
    private JLabel labelExit;
    private Runnable onLogoutCallback;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);
        loginPanel = new LoginPanel();
        receptionPanel = new ReceptionPanel();
        doctorPanel = new DoctorPanel();
        adminPanel = new AdminPanel();
        topBar = new JPanel();
        panelExit = new JPanel();
        labelExit = new JLabel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("SaludVital");
        setName("mainFrame");
        setUndecorated(true);
        ResourceManager.applyAppIcon(this);

        // Barra superior: izquierda reservada para el mini logo, derecha para salir
        topBar.setLayout(new BorderLayout());
        JLabel miniLogo = new JLabel(ResourceManager.loadIcon("logo.png", -1, 24));
        miniLogo.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        topBar.add(miniLogo, BorderLayout.WEST);
        topBar.setBackground(Color.BLACK);
        topBar.setPreferredSize(new Dimension(800, 36));

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightControls.setOpaque(false);

        panelExit.setBackground(Color.BLACK);
        panelExit.setPreferredSize(new Dimension(32, 28));
        panelExit.setLayout(new BorderLayout());

        labelExit.setFont(new Font("SansSerif", Font.BOLD, 16));
        labelExit.setForeground(Color.WHITE);
        labelExit.setText("X");
        labelExit.setHorizontalAlignment(JLabel.CENTER);
        labelExit.setVerticalAlignment(JLabel.CENTER);
        labelExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        labelExit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                handleExitClicked();
            }

            @Override
            public void mouseEntered(MouseEvent evt) {
                panelExit.setBackground(new Color(220, 53, 69));
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                panelExit.setBackground(Color.BLACK);
            }
        });

        panelExit.add(labelExit, BorderLayout.CENTER);
        rightControls.add(panelExit);
        topBar.add(rightControls, BorderLayout.EAST);

        // Contenedor central con las cartas (vistas)
        container.add(loginPanel, LOGIN_VIEW);
        container.add(receptionPanel, RECEPTION_VIEW);
        container.add(doctorPanel, DOCTOR_VIEW);
        container.add(adminPanel, ADMIN_VIEW);

        getContentPane().add(topBar, BorderLayout.PAGE_START);
        getContentPane().add(container, BorderLayout.CENTER);

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // Registra dinámicamente paneles adicionales (recepción, médico, admin, etc.)
    public void addView(JPanel panel, String viewName) {
        container.add(panel, viewName);
    }

    // Cambia la pantalla visible dentro del CardLayout
    public void showView(String viewName) {
        cardLayout.show(container, viewName);
    }

    public LoginPanel getLoginPanel() {
        return loginPanel;
    }

    public ReceptionPanel getReceptionPanel() {
        return receptionPanel;
    }

    public DoctorPanel getDoctorPanel() {
        return doctorPanel;
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }

    public void setOnLogoutCallback(Runnable onLogoutCallback) {
        this.onLogoutCallback = onLogoutCallback;
    }

    // Cierra la sesión actual, limpia el login y regresa a la pantalla inicial
    public void logout() {
        loginPanel.clearFields();
        showView(LOGIN_VIEW);
        loginPanel.focusUsernameField();
        if (onLogoutCallback != null) {
            onLogoutCallback.run();
        }
    }

    private void handleExitClicked() {
        Object[] options = {"Cerrar sesión", "Salir del sistema", "Cancelar"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "¿Qué acción deseas realizar?",
                "SaludVital - Opciones de sesión",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[2]
        );
        if (choice == 0) {
            logout();
        } else if (choice == 1) {
            System.exit(0);
        }
    }

    public void run() {
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }
}
