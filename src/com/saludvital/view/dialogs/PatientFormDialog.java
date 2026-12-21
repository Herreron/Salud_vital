package com.saludvital.view.dialogs;

import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Diálogo modal para registrar un nuevo paciente o actualizar datos existentes
public class PatientFormDialog extends JDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String CARD_AFFILIATED = "AFFILIATED";
    private static final String CARD_CORPORATE = "CORPORATE";
    private static final String CARD_PRIVATE = "PRIVATE";

    private final Patient existingPatient;
    private final List<Insurer> insurers;
    private final List<InsuranceAgreement> agreements;
    private final String prefilledDocType;
    private final String prefilledDocNumber;
    private List<Patient> existingPatients;

    private JComboBox<String> docTypeCombo;
    private JTextField docNumberField;
    private JTextField fullNameField;
    private JTextField birthDateField;
    private JLabel ageHintLabel;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField addressField;
    private JComboBox<PatientCategory> categoryCombo;

    private CardLayout categoryCardLayout;
    private JPanel categoryDetailsPanel;

    private JComboBox<Insurer> insurerCombo;
    private JComboBox<String> affiliationTypeCombo;
    private JComboBox<String> affiliationStatusCombo;

    private JComboBox<InsuranceAgreement> agreementCombo;
    private JTextField employeeCodeField;

    private JLabel errorLabel;
    private boolean confirmed;
    private Patient resultPatient;

    public PatientFormDialog(Window owner, Patient existingPatient,
                             List<Insurer> insurers, List<InsuranceAgreement> agreements,
                             String prefilledDocType, String prefilledDocNumber) {
        super(owner, buildTitle(existingPatient), ModalityType.APPLICATION_MODAL);
        this.existingPatient = existingPatient;
        this.insurers = insurers;
        this.agreements = agreements;
        this.prefilledDocType = prefilledDocType;
        this.prefilledDocNumber = prefilledDocNumber;
        this.confirmed = false;
        this.resultPatient = null;

        initComponents();
        populateFields();
        ResourceManager.applyAppIcon(this);
        pack();
        setMinimumSize(new Dimension(640, 560));
        setLocationRelativeTo(owner);
    }

    private static String buildTitle(Patient existingPatient) {
        if (existingPatient == null) {
            return "Registrar nuevo paciente";
        }
        return "Actualizar datos del paciente";
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        // Título superior
        String heading = "Registrar nuevo paciente";
        if (existingPatient != null) {
            heading = "Actualizar datos";
        }
        JLabel titleLabel = new JLabel(heading);
        titleLabel.setFont(ResourceManager.getBoldFont(24f));
        titleLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);

        // Tarjeta de formulario
        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 1: Tipo y número de documento
        docTypeCombo = new JComboBox<String>(new String[]{"CC", "TI", "CE", "Pasaporte"});
        UiStyleHelper.stylePillComboBox(docTypeCombo);
        docTypeCombo.setPreferredSize(new Dimension(140, 38));

        docNumberField = new JTextField();
        UiStyleHelper.stylePillTextField(docNumberField, "Ej. 12345678");
        docNumberField.setPreferredSize(new Dimension(220, 38));

        addFieldPair(formCard, gbc, 0, 0, "Tipo de documento", docTypeCombo, 0.35);
        addFieldPair(formCard, gbc, 1, 0, "Número de documento *", docNumberField, 0.65);

        // Fila 2: Nombre completo
        fullNameField = new JTextField();
        UiStyleHelper.stylePillTextField(fullNameField, "Nombres y apellidos completos");
        fullNameField.setPreferredSize(new Dimension(400, 38));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        formCard.add(createFieldLabel("Nombre completo *"), gbc);
        gbc.gridy = 3;
        formCard.add(fullNameField, gbc);
        gbc.gridwidth = 1;

        // Fila 3: Fecha de nacimiento + calendario + teléfono
        JPanel birthPanel = new JPanel(new BorderLayout(6, 0));
        birthPanel.setOpaque(false);
        birthDateField = new JTextField();
        UiStyleHelper.stylePillTextField(birthDateField, "dd/MM/yyyy");
        birthDateField.setPreferredSize(new Dimension(160, 38));

        JButton calButton = new JButton(ResourceManager.loadIcon("calendario.png", 20, 20));
        UiStyleHelper.styleSecondaryButton(calButton);
        calButton.setPreferredSize(new Dimension(44, 38));
        calButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openBirthDateCalendar();
            }
        });

        ageHintLabel = new JLabel(" ");
        ageHintLabel.setFont(ResourceManager.getRegularFont(12f));
        ageHintLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        JPanel birthInputRow = new JPanel(new BorderLayout(6, 0));
        birthInputRow.setOpaque(false);
        birthInputRow.add(birthDateField, BorderLayout.CENTER);
        birthInputRow.add(calButton, BorderLayout.EAST);

        birthPanel.add(birthInputRow, BorderLayout.CENTER);
        birthPanel.add(ageHintLabel, BorderLayout.SOUTH);

        phoneField = new JTextField();
        UiStyleHelper.stylePillTextField(phoneField, "Ej. 3105551234");
        phoneField.setPreferredSize(new Dimension(200, 38));

        addFieldPair(formCard, gbc, 0, 4, "Fecha de nacimiento (dd/MM/yyyy)", birthPanel, 0.5);
        addFieldPair(formCard, gbc, 1, 4, "Teléfono *", phoneField, 0.5);

        // Fila 4: Correo y dirección
        emailField = new JTextField();
        UiStyleHelper.stylePillTextField(emailField, "correo@ejemplo.com");
        emailField.setPreferredSize(new Dimension(200, 38));

        addressField = new JTextField();
        UiStyleHelper.stylePillTextField(addressField, "Dirección de residencia");
        addressField.setPreferredSize(new Dimension(200, 38));

        addFieldPair(formCard, gbc, 0, 6, "Correo electrónico", emailField, 0.5);
        addFieldPair(formCard, gbc, 1, 6, "Dirección", addressField, 0.5);

        // Fila 5: Selector de categoría
        categoryCombo = new JComboBox<PatientCategory>(PatientCategory.values());
        UiStyleHelper.stylePillComboBox(categoryCombo);
        categoryCombo.setPreferredSize(new Dimension(300, 38));
        categoryCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    updateCategoryCard();
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        formCard.add(createFieldLabel("Categoría del paciente *"), gbc);
        gbc.gridy = 9;
        formCard.add(categoryCombo, gbc);

        // Panel dinámico según categoría
        categoryCardLayout = new CardLayout();
        categoryDetailsPanel = new JPanel(categoryCardLayout);
        categoryDetailsPanel.setOpaque(false);
        categoryDetailsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        categoryDetailsPanel.add(buildAffiliatedPanel(), CARD_AFFILIATED);
        categoryDetailsPanel.add(buildCorporatePanel(), CARD_CORPORATE);
        categoryDetailsPanel.add(buildPrivatePanel(), CARD_PRIVATE);

        gbc.gridy = 10;
        gbc.gridwidth = 2;
        formCard.add(categoryDetailsPanel, gbc);

        // Mensaje de error inline
        errorLabel = new JLabel(" ");
        errorLabel.setFont(ResourceManager.getRegularFont(13f));
        errorLabel.setForeground(UiStyleHelper.DANGER_RED);
        gbc.gridy = 11;
        formCard.add(errorLabel, gbc);

        // Botones inferiores
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton cancelButton = new JButton("Cancelar");
        UiStyleHelper.styleSecondaryButton(cancelButton);
        cancelButton.setPreferredSize(new Dimension(130, 40));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });

        String saveText = "Registrar paciente";
        if (existingPatient != null) {
            saveText = "Guardar cambios";
        }
        JButton saveButton = new JButton(saveText);
        UiStyleHelper.stylePrimaryButton(saveButton);
        saveButton.setPreferredSize(new Dimension(170, 40));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSave();
            }
        });

        footer.add(cancelButton);
        footer.add(saveButton);

        root.add(titleLabel, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildAffiliatedPanel() {
        RoundedPanel panel = new RoundedPanel(14, UiStyleHelper.BORDER_SOFT, 1);
        panel.setBackground(new Color(248, 250, 252));
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        insurerCombo = new JComboBox<Insurer>();
        if (insurers != null) {
            for (int i = 0; i < insurers.size(); i++) {
                insurerCombo.addItem(insurers.get(i));
            }
        }
        UiStyleHelper.stylePillComboBox(insurerCombo);
        insurerCombo.setPreferredSize(new Dimension(220, 36));

        affiliationTypeCombo = new JComboBox<String>(new String[]{"Cotizante", "Beneficiario"});
        UiStyleHelper.stylePillComboBox(affiliationTypeCombo);
        affiliationTypeCombo.setPreferredSize(new Dimension(160, 36));

        affiliationStatusCombo = new JComboBox<String>(new String[]{"Activo", "Inactivo", "Suspendido"});
        UiStyleHelper.stylePillComboBox(affiliationStatusCombo);
        affiliationStatusCombo.setPreferredSize(new Dimension(140, 36));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panel.add(createFieldLabel("Aseguradora / EPS *"), gbc);
        gbc.gridy = 1;
        panel.add(insurerCombo, gbc);

        gbc.gridwidth = 1;
        addFieldPair(panel, gbc, 0, 2, "Tipo de afiliación", affiliationTypeCombo, 0.5);
        addFieldPair(panel, gbc, 1, 2, "Estado de afiliación", affiliationStatusCombo, 0.5);

        return panel;
    }

    private JPanel buildCorporatePanel() {
        RoundedPanel panel = new RoundedPanel(14, UiStyleHelper.BORDER_SOFT, 1);
        panel.setBackground(new Color(248, 250, 252));
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        agreementCombo = new JComboBox<InsuranceAgreement>();
        if (agreements != null) {
            for (int i = 0; i < agreements.size(); i++) {
                agreementCombo.addItem(agreements.get(i));
            }
        }
        UiStyleHelper.stylePillComboBox(agreementCombo);
        agreementCombo.setPreferredSize(new Dimension(420, 36));

        employeeCodeField = new JTextField();
        UiStyleHelper.stylePillTextField(employeeCodeField, "Ej. TV-4021");
        employeeCodeField.setPreferredSize(new Dimension(220, 36));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createFieldLabel("Empresa de convenio (% descuento y vigencia) *"), gbc);
        gbc.gridy = 1;
        panel.add(agreementCombo, gbc);
        gbc.gridy = 2;
        panel.add(createFieldLabel("Código o carné de empleado *"), gbc);
        gbc.gridy = 3;
        panel.add(employeeCodeField, gbc);

        return panel;
    }

    private JPanel buildPrivatePanel() {
        RoundedPanel panel = new RoundedPanel(14, UiStyleHelper.BORDER_SOFT, 1);
        panel.setBackground(new Color(248, 250, 252));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 14));

        JLabel infoLabel = new JLabel("Paciente particular: no requiere aseguradora ni convenio empresarial.");
        infoLabel.setFont(ResourceManager.getRegularFont(14f));
        infoLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        panel.add(infoLabel);
        return panel;
    }

    private void addFieldPair(JPanel panel, GridBagConstraints gbc, int col, int labelRow,
                              String labelText, java.awt.Component component, double weightX) {
        gbc.gridx = col;
        gbc.gridy = labelRow;
        gbc.gridwidth = 1;
        gbc.weightx = weightX;
        panel.add(createFieldLabel(labelText), gbc);
        gbc.gridy = labelRow + 1;
        panel.add(component, gbc);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ResourceManager.getBoldFont(13f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        return label;
    }

    private void openBirthDateCalendar() {
        LocalDate initial = parseDateOrNull(birthDateField.getText().trim());
        LocalDate picked = CalendarDialog.showDialog(this, initial, false);
        if (picked != null) {
            birthDateField.setText(picked.format(DATE_FORMATTER));
            updateAgeHint(picked);
        }
    }

    private void updateAgeHint(LocalDate birthDate) {
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            ageHintLabel.setText(" ");
            return;
        }
        int years = Period.between(birthDate, LocalDate.now()).getYears();
        ageHintLabel.setText("Edad calculada: " + years + " años");
    }

    private void updateCategoryCard() {
        PatientCategory selected = (PatientCategory) categoryCombo.getSelectedItem();
        if (selected == PatientCategory.AFFILIATED) {
            categoryCardLayout.show(categoryDetailsPanel, CARD_AFFILIATED);
        } else if (selected == PatientCategory.CORPORATE_AGREEMENT) {
            categoryCardLayout.show(categoryDetailsPanel, CARD_CORPORATE);
        } else {
            categoryCardLayout.show(categoryDetailsPanel, CARD_PRIVATE);
        }
    }

    public void setExistingPatients(List<Patient> existingPatients) {
        this.existingPatients = existingPatients;
    }

    private void populateFields() {
        if (existingPatient == null) {
            if (prefilledDocType != null && !prefilledDocType.trim().isEmpty()) {
                docTypeCombo.setSelectedItem(prefilledDocType.trim());
            }
            if (prefilledDocNumber != null && !prefilledDocNumber.trim().isEmpty()) {
                docNumberField.setText(prefilledDocNumber.trim());
            }
            categoryCombo.setSelectedItem(PatientCategory.PRIVATE);
            updateCategoryCard();
            return;
        }

        docTypeCombo.setSelectedItem(existingPatient.getDocumentType());
        docNumberField.setText(existingPatient.getDocumentNumber());
        fullNameField.setText(existingPatient.getName());
        if (existingPatient.getBirthDate() != null) {
            birthDateField.setText(existingPatient.getBirthDate().format(DATE_FORMATTER));
            updateAgeHint(existingPatient.getBirthDate());
        }
        phoneField.setText(existingPatient.getPhone());
        emailField.setText(existingPatient.getEmail());
        addressField.setText(existingPatient.getAddress());

        if (existingPatient.getCategory() != null) {
            categoryCombo.setSelectedItem(existingPatient.getCategory());
        } else {
            categoryCombo.setSelectedItem(PatientCategory.PRIVATE);
        }
        updateCategoryCard();

        if (existingPatient.getCategory() == PatientCategory.AFFILIATED) {
            selectInsurerById(existingPatient.getInsurerId());
            if (existingPatient.getAffiliationType() != null) {
                affiliationTypeCombo.setSelectedItem(existingPatient.getAffiliationType());
            }
            if (existingPatient.getAffiliationStatus() != null) {
                affiliationStatusCombo.setSelectedItem(existingPatient.getAffiliationStatus());
            }
        } else if (existingPatient.getCategory() == PatientCategory.CORPORATE_AGREEMENT) {
            selectAgreementById(existingPatient.getAgreementId());
            if (existingPatient.getEmployeeCode() != null) {
                employeeCodeField.setText(existingPatient.getEmployeeCode());
            }
        }
    }

    private void selectInsurerById(Integer insurerId) {
        if (insurerId == null || insurerCombo == null) {
            return;
        }
        for (int i = 0; i < insurerCombo.getItemCount(); i++) {
            Insurer item = insurerCombo.getItemAt(i);
            if (item.getId() == insurerId.intValue()) {
                insurerCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectAgreementById(Integer agreementId) {
        if (agreementId == null || agreementCombo == null) {
            return;
        }
        for (int i = 0; i < agreementCombo.getItemCount(); i++) {
            InsuranceAgreement item = agreementCombo.getItemAt(i);
            if (item.getId() == agreementId.intValue()) {
                agreementCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleSave() {
        String docType = (String) docTypeCombo.getSelectedItem();
        String docNumber = docNumberField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();
        String birthText = birthDateField.getText().trim();
        PatientCategory category = (PatientCategory) categoryCombo.getSelectedItem();

        if (docNumber.isEmpty()) {
            errorLabel.setText("El número de documento es obligatorio.");
            return;
        }
        if (existingPatients != null) {
            for (int i = 0; i < existingPatients.size(); i++) {
                Patient other = existingPatients.get(i);
                boolean isDifferent = existingPatient == null || other.getId() != existingPatient.getId();
                boolean sameType = other.getDocumentType() != null
                        && other.getDocumentType().equalsIgnoreCase(docType);
                boolean sameNumber = other.getDocumentNumber() != null
                        && other.getDocumentNumber().equalsIgnoreCase(docNumber);
                if (isDifferent && sameType && sameNumber) {
                    errorLabel.setText("Ya existe otro paciente registrado con ese documento.");
                    return;
                }
            }
        }
        if (fullName.isEmpty()) {
            errorLabel.setText("El nombre completo es obligatorio.");
            return;
        }
        if (phone.isEmpty()) {
            errorLabel.setText("El teléfono es obligatorio.");
            return;
        }

        LocalDate birthDate = null;
        if (!birthText.isEmpty()) {
            birthDate = parseDateOrNull(birthText);
            if (birthDate == null) {
                errorLabel.setText("La fecha de nacimiento debe tener formato dd/MM/yyyy.");
                return;
            }
            if (birthDate.isAfter(LocalDate.now())) {
                errorLabel.setText("La fecha de nacimiento no puede ser futura.");
                return;
            }
        }

        Patient target;
        if (existingPatient != null) {
            target = existingPatient;
        } else {
            target = new Patient();
        }

        target.setDocumentType(docType);
        target.setDocumentNumber(docNumber);
        target.setName(fullName);
        target.setBirthDate(birthDate);
        target.setPhone(phone);
        target.setEmail(email);
        target.setAddress(address);
        target.setCategory(category);
        target.setActive(true);

        // Limpiar atributos de categorías anteriores antes de asignar los actuales
        target.setInsurerId(null);
        target.setInsurerName(null);
        target.setAffiliationType(null);
        target.setAffiliationStatus(null);
        target.setAgreementId(null);
        target.setAgreementName(null);
        target.setEmployeeCode(null);

        if (category == PatientCategory.AFFILIATED) {
            Insurer selectedInsurer = (Insurer) insurerCombo.getSelectedItem();
            if (selectedInsurer == null) {
                errorLabel.setText("Selecciona una aseguradora o EPS.");
                return;
            }
            target.setInsurerId(selectedInsurer.getId());
            target.setInsurerName(selectedInsurer.getName());
            target.setAffiliationType((String) affiliationTypeCombo.getSelectedItem());
            target.setAffiliationStatus((String) affiliationStatusCombo.getSelectedItem());
        } else if (category == PatientCategory.CORPORATE_AGREEMENT) {
            InsuranceAgreement selectedAgreement = (InsuranceAgreement) agreementCombo.getSelectedItem();
            String employeeCode = employeeCodeField.getText().trim();
            if (selectedAgreement == null) {
                errorLabel.setText("Selecciona una empresa de convenio.");
                return;
            }
            if (employeeCode.isEmpty()) {
                errorLabel.setText("Ingresa el código o carné de empleado del convenio.");
                return;
            }
            target.setAgreementId(selectedAgreement.getId());
            target.setAgreementName(selectedAgreement.getCompanyName());
            target.setEmployeeCode(employeeCode);
        }

        this.resultPatient = target;
        this.confirmed = true;
        dispose();
    }

    private LocalDate parseDateOrNull(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Patient getResultPatient() {
        return resultPatient;
    }
}
