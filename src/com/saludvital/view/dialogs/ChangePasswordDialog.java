package com.saludvital.view.dialogs;

import com.saludvital.dao.UserDAO;
import com.saludvital.model.Employee;
import com.saludvital.util.ResourceManager;
import com.saludvital.util.ValidationUtil;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

// Diálogo modal reutilizable de saludo y cambio de contraseña para todos los empleados
public class ChangePasswordDialog extends JDialog {

    private final Employee employee;
    private final UserDAO userDAO;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JLabel errorLabel;

    public ChangePasswordDialog(Window owner, Employee employee, UserDAO userDAO) {
        super(owner, "Mi perfil - Actualizar contraseña", ModalityType.APPLICATION_MODAL);
        this.employee = employee;
        this.userDAO = userDAO;

        initComponents();
        ResourceManager.applyAppIcon(this);
        pack();
        setMinimumSize(new Dimension(460, 440));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Saludo y datos de sesión
        RoundedPanel headerCard = UiStyleHelper.createCardPanel(18);
        headerCard.setLayout(new BoxLayout(headerCard, BoxLayout.Y_AXIS));
        headerCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        String roleText = "";
        if (employee.getRole() != null) {
            roleText = employee.getRole().getDisplayName();
        }
        JLabel greetingLabel = new JLabel("¡Hola, " + safeText(employee.getName()) + "!");
        greetingLabel.setFont(ResourceManager.getBoldFont(22f));
        greetingLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);
        greetingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel infoLabel = new JLabel(roleText + "  •  Usuario: " + safeText(employee.getUsername()));
        infoLabel.setFont(ResourceManager.getBoldFont(13f));
        infoLabel.setForeground(UiStyleHelper.TEXT_DARK);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLabel = new JLabel("Correo: " + safeText(employee.getEmail()));
        emailLabel.setFont(ResourceManager.getRegularFont(13f));
        emailLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerCard.add(greetingLabel);
        headerCard.add(Box.createVerticalStrut(4));
        headerCard.add(infoLabel);
        headerCard.add(Box.createVerticalStrut(2));
        headerCard.add(emailLabel);

        // Formulario de cambio de contraseña
        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JLabel sectionTitle = new JLabel("Actualizar contraseña");
        sectionTitle.setFont(ResourceManager.getBoldFont(16f));
        sectionTitle.setForeground(UiStyleHelper.TEXT_DARK);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hintLabel = new JLabel("Si aún usas tu número de cédula como clave, te recomendamos cambiarla.");
        hintLabel.setFont(ResourceManager.getRegularFont(12f));
        hintLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentPasswordField = new JPasswordField();
        UiStyleHelper.stylePillTextField(currentPasswordField, "Contraseña actual");
        newPasswordField = new JPasswordField();
        UiStyleHelper.stylePillTextField(newPasswordField, "Nueva contraseña (mín. 4 caracteres)");
        confirmPasswordField = new JPasswordField();
        UiStyleHelper.stylePillTextField(confirmPasswordField, "Confirmar nueva contraseña");

        errorLabel = new JLabel(" ");
        errorLabel.setFont(ResourceManager.getBoldFont(12f));
        errorLabel.setForeground(UiStyleHelper.DANGER_RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(sectionTitle);
        formCard.add(Box.createVerticalStrut(2));
        formCard.add(hintLabel);
        formCard.add(Box.createVerticalStrut(12));
        addField(formCard, "Contraseña actual", currentPasswordField);
        addField(formCard, "Nueva contraseña", newPasswordField);
        addField(formCard, "Confirmar nueva contraseña", confirmPasswordField);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(errorLabel);

        // Botones
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton cancelButton = new JButton("Cancelar");
        UiStyleHelper.styleSecondaryButton(cancelButton);
        cancelButton.setPreferredSize(new Dimension(115, 36));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        JButton saveButton = new JButton("Actualizar contraseña");
        UiStyleHelper.stylePrimaryButton(saveButton);
        saveButton.setPreferredSize(new Dimension(180, 36));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdatePassword();
            }
        });

        footer.add(cancelButton);
        footer.add(saveButton);

        root.add(headerCard, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addField(JPanel panel, String labelText, JPasswordField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(ResourceManager.getBoldFont(13f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setPreferredSize(new Dimension(380, 38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(3));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private void handleUpdatePassword() {
        String current = new String(currentPasswordField.getPassword()).trim();
        String next = new String(newPasswordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();

        if (current.isEmpty() || next.isEmpty() || confirm.isEmpty()) {
            errorLabel.setText("Completa los tres campos de contraseña.");
            return;
        }
        if (!current.equals(employee.getPassword())) {
            errorLabel.setText("La contraseña actual no es correcta.");
            return;
        }
        if (next.length() < 4) {
            errorLabel.setText("La nueva contraseña debe tener al menos 4 caracteres.");
            return;
        }
        if (!next.equals(confirm)) {
            errorLabel.setText("La confirmación no coincide con la nueva contraseña.");
            return;
        }

        employee.setPassword(next);
        userDAO.updateEmployee(employee);

        JOptionPane.showMessageDialog(
                this,
                "Tu contraseña ha sido actualizada correctamente.",
                "Contraseña actualizada",
                JOptionPane.INFORMATION_MESSAGE
        );
        dispose();
    }

    private String safeText(String value) {
        if (value == null) {
            return "-";
        }
        return ValidationUtil.safeText(value);
    }
}
