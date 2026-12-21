package com.saludvital.view.dialogs;

import com.saludvital.model.Employee;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

// Diálogo informativo con credenciales autogeneradas al registrar un nuevo empleado
public class EmployeeCredentialsDialog extends JDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Employee employee;
    private final String specialtyName;

    public EmployeeCredentialsDialog(Window owner, Employee employee, String specialtyName) {
        super(owner, "Credenciales de nuevo empleado", ModalityType.APPLICATION_MODAL);
        this.employee = employee;
        this.specialtyName = specialtyName;

        initComponents();
        ResourceManager.applyAppIcon(this);
        pack();
        setMinimumSize(new Dimension(500, 420));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel headerStack = new JPanel();
        headerStack.setLayout(new BoxLayout(headerStack, BoxLayout.Y_AXIS));
        headerStack.setOpaque(false);

        JLabel title = new JLabel("Empleado registrado exitosamente");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.PRIMARY_TEAL);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("El sistema generó automáticamente las credenciales de acceso inicial:");
        subtitle.setFont(ResourceManager.getRegularFont(13f));
        subtitle.setForeground(UiStyleHelper.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerStack.add(title);
        headerStack.add(Box.createVerticalStrut(4));
        headerStack.add(subtitle);

        RoundedPanel summaryCard = UiStyleHelper.createCardPanel(18);
        summaryCard.setLayout(new GridBagLayout());
        summaryCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addInfoRow(summaryCard, gbc, row++, "Nombre completo:", safeText(employee.getName()));
        addInfoRow(summaryCard, gbc, row++, "Documento:",
                safeText(employee.getDocumentType()) + " " + safeText(employee.getDocumentNumber()));

        String roleText = "-";
        if (employee.getRole() != null) {
            roleText = employee.getRole().getDisplayName();
        }
        addInfoRow(summaryCard, gbc, row++, "Rol:", roleText);

        if (specialtyName != null && !specialtyName.trim().isEmpty()) {
            addInfoRow(summaryCard, gbc, row++, "Especialidad:", specialtyName);
        }

        String hireText = "-";
        if (employee.getHireDate() != null) {
            hireText = employee.getHireDate().format(DATE_FMT);
        }
        addInfoRow(summaryCard, gbc, row++, "Fecha de ingreso:", hireText);

        addHighlightRow(summaryCard, gbc, row++, "Usuario generado:", safeText(employee.getUsername()));
        addHighlightRow(summaryCard, gbc, row++, "Correo institucional:", safeText(employee.getEmail()));
        addHighlightRow(summaryCard, gbc, row, "Contraseña inicial:", safeText(employee.getPassword()) + " (cédula)");

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton printButton = new JButton("Imprimir reporte");
        UiStyleHelper.styleSecondaryButton(printButton);
        printButton.setPreferredSize(new Dimension(150, 36));
        printButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(
                        EmployeeCredentialsDialog.this,
                        "Reporte impreso",
                        "Impresión de reporte",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        JButton closeButton = new JButton("Cerrar");
        UiStyleHelper.stylePrimaryButton(closeButton);
        closeButton.setPreferredSize(new Dimension(115, 36));
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        footer.add(printButton);
        footer.add(closeButton);

        root.add(headerStack, BorderLayout.NORTH);
        root.add(summaryCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String key, String val) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.40;
        JLabel keyLbl = new JLabel(key);
        keyLbl.setFont(ResourceManager.getBoldFont(13f));
        keyLbl.setForeground(UiStyleHelper.TEXT_MUTED);
        panel.add(keyLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.60;
        JLabel valLbl = new JLabel(val);
        valLbl.setFont(ResourceManager.getRegularFont(14f));
        valLbl.setForeground(UiStyleHelper.TEXT_DARK);
        panel.add(valLbl, gbc);
    }

    private void addHighlightRow(JPanel panel, GridBagConstraints gbc, int row, String key, String val) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.40;
        JLabel keyLbl = new JLabel(key);
        keyLbl.setFont(ResourceManager.getBoldFont(13f));
        keyLbl.setForeground(UiStyleHelper.PRIMARY_TEAL_HOVER);
        panel.add(keyLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.60;
        JLabel valLbl = new JLabel(val);
        valLbl.setFont(ResourceManager.getBoldFont(14f));
        valLbl.setForeground(UiStyleHelper.PRIMARY_TEAL);
        panel.add(valLbl, gbc);
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        return value;
    }
}
