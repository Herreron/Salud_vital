package com.saludvital.view.components;

import com.saludvital.util.ResourceManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Barra blanca reutilizable con marca textual, pestañas opcionales y pastilla de usuario
public class ModuleHeaderPanel extends JPanel {

    private final JPanel tabsPanel;
    private final Map<String, JButton> tabButtons;
    private final AvatarCircleLabel avatarLabel;
    private final JLabel userInfoLabel;
    private final JButton logoutButton;
    private final JPanel userIdentity;

    public ModuleHeaderPanel(String userName, String roleLabel) {
        this.tabButtons = new LinkedHashMap<String, JButton>();

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, 48));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyleHelper.BORDER_SOFT));

        // Izquierda: nombre del sistema (sin repetir logo PNG) + pestañas
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);

        JLabel brandLabel = new JLabel("SaludVital");
        brandLabel.setFont(ResourceManager.getBoldFont(20f));
        brandLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);
        brandLabel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 18));
        leftPanel.add(brandLabel);

        this.tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.tabsPanel.setOpaque(false);
        leftPanel.add(this.tabsPanel);

        add(leftPanel, BorderLayout.WEST);

        // Derecha: pastilla cian pálido con avatar circular, usuario/rol y botón cerrar sesión
        JPanel rightWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        rightWrapper.setOpaque(false);

        RoundedPanel userPill = new RoundedPanel(20, UiStyleHelper.PRIMARY_TEAL, 1);
        userPill.setBackground(UiStyleHelper.TEAL_PALE_BG);
        userPill.setLayout(new BorderLayout(12, 0));
        userPill.setPreferredSize(null);
        userPill.setMinimumSize(new Dimension(190, 36));
        userPill.setMaximumSize(new Dimension(420, 36));
        userPill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 12));

        this.avatarLabel = new AvatarCircleLabel(extractInitials(userName));
        this.userInfoLabel = new JLabel(buildUserDisplayText(userName, roleLabel));
        this.userInfoLabel.setFont(ResourceManager.getRegularFont(14f));
        this.userInfoLabel.setForeground(UiStyleHelper.TEXT_DARK);

        this.logoutButton = new JButton(ResourceManager.loadIcon("sesion.png", 20, 20));
        this.logoutButton.setToolTipText("Cerrar sesión");
        this.logoutButton.setContentAreaFilled(false);
        this.logoutButton.setBorderPainted(false);
        this.logoutButton.setFocusPainted(false);
        this.logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.logoutButton.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        this.userIdentity = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        this.userIdentity.setOpaque(false);
        this.userIdentity.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.userIdentity.setToolTipText("Mi perfil / Actualizar contraseña");
        this.userIdentity.add(this.avatarLabel);
        this.userIdentity.add(this.userInfoLabel);

        this.avatarLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.userInfoLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        userPill.add(this.userIdentity, BorderLayout.CENTER);
        userPill.add(this.logoutButton, BorderLayout.EAST);

        rightWrapper.add(userPill);
        add(rightWrapper, BorderLayout.EAST);
    }

    public void addTab(String tabId, String label, ActionListener listener) {
        JButton tabButton = new JButton(label);
        tabButton.setFont(ResourceManager.getRegularFont(15f));
        tabButton.setForeground(UiStyleHelper.TEXT_DARK);
        tabButton.setBackground(Color.WHITE);
        tabButton.setFocusPainted(false);
        tabButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tabButton.setPreferredSize(new Dimension(170, 47));
        tabButton.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.WHITE));
        tabButton.setOpaque(true);
        tabButton.addActionListener(listener);

        tabButtons.put(tabId, tabButton);
        tabsPanel.add(tabButton);
        tabsPanel.revalidate();
        tabsPanel.repaint();
    }

    public void setActiveTab(String tabId) {
        for (Map.Entry<String, JButton> entry : tabButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(tabId)) {
                btn.setBackground(UiStyleHelper.TEAL_PALE_BG);
                btn.setFont(ResourceManager.getBoldFont(15f));
                btn.setForeground(UiStyleHelper.TEXT_DARK);
                btn.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UiStyleHelper.PRIMARY_TEAL));
            } else {
                btn.setBackground(Color.WHITE);
                btn.setFont(ResourceManager.getRegularFont(15f));
                btn.setForeground(UiStyleHelper.TEXT_DARK);
                btn.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.WHITE));
            }
        }
    }

    public void setUserProfile(String userName, String roleLabel) {
        avatarLabel.setInitials(extractInitials(userName));
        userInfoLabel.setText(buildUserDisplayText(userName, roleLabel));
    }

    public void addLogoutListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }

    public void addProfileListener(final ActionListener listener) {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (listener != null) {
                    listener.actionPerformed(new ActionEvent(ModuleHeaderPanel.this,
                            ActionEvent.ACTION_PERFORMED, "PROFILE"));
                }
            }
        };
        userIdentity.addMouseListener(adapter);
        avatarLabel.addMouseListener(adapter);
        userInfoLabel.addMouseListener(adapter);
    }

    private String buildUserDisplayText(String userName, String roleLabel) {
        String safeName = formatShortName(userName);
        if (roleLabel != null && !roleLabel.trim().isEmpty()) {
            return safeName + " - " + roleLabel;
        }
        return safeName;
    }

    private String formatShortName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Usuario";
        }
        String[] parts = fullName.trim().split("\\s+");
        int startIndex = 0;
        if (parts.length > 1) {
            String firstLower = parts[0].toLowerCase();
            if (firstLower.equals("dr.") || firstLower.equals("dra.")
                    || firstLower.equals("dr") || firstLower.equals("dra")) {
                startIndex = 1;
            }
        }
        int count = parts.length - startIndex;
        if (count == 1) {
            return parts[startIndex];
        }
        return parts[startIndex] + " " + parts[parts.length - 1];
    }

    private String extractInitials(String fullName) {
        String shortName = formatShortName(fullName);
        if (shortName == null || shortName.isEmpty()) {
            return "US";
        }
        String[] parts = shortName.trim().split("\\s+");
        if (parts.length == 1) {
            if (parts[0].length() >= 2) {
                return parts[0].substring(0, 2).toUpperCase();
            }
            return parts[0].substring(0, 1).toUpperCase();
        }
        String first = parts[0].substring(0, 1).toUpperCase();
        String second = parts[parts.length - 1].substring(0, 1).toUpperCase();
        return first + second;
    }
}
