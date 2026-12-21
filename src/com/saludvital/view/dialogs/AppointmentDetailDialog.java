package com.saludvital.view.dialogs;

import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.Patient;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.Color;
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
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

// Diálogo modal en solo lectura con el detalle clínico completo de una atención
public class AppointmentDetailDialog extends JDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final Appointment appointment;
    private final Patient patient;
    private final List<AppointmentServiceCharge> serviceCharges;
    private final List<PrescriptionItem> prescriptionItems;

    public AppointmentDetailDialog(Window owner, Appointment appointment, Patient patient,
                                   List<AppointmentServiceCharge> serviceCharges,
                                   List<PrescriptionItem> prescriptionItems) {
        super(owner, "Detalle de atención clínica", ModalityType.APPLICATION_MODAL);
        this.appointment = appointment;
        this.patient = patient;
        this.serviceCharges = serviceCharges;
        this.prescriptionItems = prescriptionItems;

        initComponents();
        ResourceManager.applyAppIcon(this);
        pack();
        setMinimumSize(new Dimension(760, 620));
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Encabezado con turno y estado
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JLabel title = new JLabel("Detalle de atención clínica");
        title.setFont(ResourceManager.getBoldFont(24f));
        title.setForeground(UiStyleHelper.PRIMARY_TEAL);

        JLabel statusBadge = new JLabel(appointment.getStatus().getDisplayName());
        UiStyleHelper.styleStatusLabel(statusBadge, appointment.getStatus().name());
        statusBadge.setPreferredSize(new Dimension(115, 28));

        topHeader.add(title, BorderLayout.WEST);
        topHeader.add(statusBadge, BorderLayout.EAST);

        // Contenido principal apilado
        JPanel contentStack = new JPanel();
        contentStack.setLayout(new BoxLayout(contentStack, BoxLayout.Y_AXIS));
        contentStack.setOpaque(false);

        contentStack.add(buildSummaryCard());
        contentStack.add(Box.createVerticalStrut(12));
        contentStack.add(buildEvaluationCard());
        contentStack.add(Box.createVerticalStrut(12));
        contentStack.add(buildOrdersCard());

        // Pie con botón Cerrar
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);

        JButton closeButton = new JButton("Cerrar");
        UiStyleHelper.stylePrimaryButton(closeButton);
        closeButton.setPreferredSize(new Dimension(130, 38));
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        footer.add(closeButton);

        root.add(topHeader, BorderLayout.NORTH);
        root.add(contentStack, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private RoundedPanel buildSummaryCard() {
        RoundedPanel card = new RoundedPanel(18, UiStyleHelper.PRIMARY_TEAL, 1);
        card.setBackground(UiStyleHelper.TEAL_PALE_BG);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 14);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String patientName = appointment.getPatientName();
        String patientDoc = appointment.getPatientDocument();
        if (patient != null) {
            patientName = patient.getName();
            patientDoc = patient.getDocumentType() + " " + patient.getDocumentNumber();
        }

        String dateStr = "-";
        if (appointment.getDate() != null) {
            dateStr = appointment.getDate().format(DATE_FMT);
        }
        String timeStr = "-";
        if (appointment.getStartTime() != null) {
            timeStr = appointment.getStartTime().format(TIME_FMT);
        }

        addInfoPair(card, gbc, 0, 0, "Paciente:", patientName, 0.55);
        addInfoPair(card, gbc, 1, 0, "Documento:", patientDoc, 0.45);
        addInfoPair(card, gbc, 0, 1, "Fecha y hora:", dateStr + "  \u00B7  " + timeStr, 0.55);
        addInfoPair(card, gbc, 1, 1, "Tipo de consulta:", appointment.getConsultationTypeName(), 0.45);
        addInfoPair(card, gbc, 0, 2, "Médico tratante:", appointment.getDoctorName(), 0.55);
        addInfoPair(card, gbc, 1, 2, "Especialidad:", appointment.getSpecialtyName(), 0.45);

        return card;
    }

    private void addInfoPair(JPanel panel, GridBagConstraints gbc, int col, int row,
                             String labelText, String valueText, double weightX) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = weightX;
        String safeVal = "-";
        if (valueText != null && !valueText.trim().isEmpty()) {
            safeVal = valueText.trim();
        }
        JLabel pairLabel = new JLabel("<html><b>" + labelText + "</b> " + safeVal + "</html>");
        pairLabel.setFont(ResourceManager.getRegularFont(14f));
        pairLabel.setForeground(UiStyleHelper.TEXT_DARK);
        panel.add(pairLabel, gbc);
    }

    private RoundedPanel buildEvaluationCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Evaluación médica y diagnóstico");
        title.setFont(ResourceManager.getBoldFont(16f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        String evaluationText = "Sin evaluación registrada.";
        if (appointment.getClinicalEvaluation() != null
                && !appointment.getClinicalEvaluation().trim().isEmpty()) {
            evaluationText = appointment.getClinicalEvaluation().trim();
        }

        JTextArea area = new JTextArea(evaluationText, 4, 40);
        area.setFont(ResourceManager.getRegularFont(14f));
        area.setForeground(UiStyleHelper.TEXT_DARK);
        area.setBackground(new Color(248, 250, 252));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(UiStyleHelper.BORDER_SOFT, 1));
        scroll.setPreferredSize(new Dimension(0, 105));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel buildOrdersCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Servicios adicionales autorizados
        JPanel servicesSection = new JPanel(new BorderLayout(0, 6));
        servicesSection.setOpaque(false);

        JLabel srvTitle = new JLabel("Servicios adicionales autorizados");
        srvTitle.setFont(ResourceManager.getBoldFont(15f));
        srvTitle.setForeground(UiStyleHelper.PRIMARY_TEAL);

        DefaultTableModel srvModel = new DefaultTableModel(
                new String[]{"Servicio", "Cantidad", "Observaciones"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        if (serviceCharges != null && !serviceCharges.isEmpty()) {
            for (int i = 0; i < serviceCharges.size(); i++) {
                AppointmentServiceCharge c = serviceCharges.get(i);
                String notes = "-";
                if (c.getNotes() != null && !c.getNotes().trim().isEmpty()) {
                    notes = c.getNotes().trim();
                }
                srvModel.addRow(new Object[]{c.getServiceName(), c.getQuantity(), notes});
            }
        } else {
            srvModel.addRow(new Object[]{"Sin servicios adicionales autorizados", "-", "-"});
        }

        JTable srvTable = new JTable(srvModel);
        UiStyleHelper.styleCleanTable(srvTable);
        srvTable.setRowHeight(32);
        JScrollPane srvScroll = new JScrollPane(srvTable);
        UiStyleHelper.styleTableScrollPane(srvScroll);
        srvScroll.setPreferredSize(new Dimension(0, 95));

        servicesSection.add(srvTitle, BorderLayout.NORTH);
        servicesSection.add(srvScroll, BorderLayout.CENTER);

        // Medicamentos recetados
        JPanel medsSection = new JPanel(new BorderLayout(0, 6));
        medsSection.setOpaque(false);

        JLabel medTitle = new JLabel("Medicamentos recetados");
        medTitle.setFont(ResourceManager.getBoldFont(15f));
        medTitle.setForeground(UiStyleHelper.PRIMARY_TEAL);

        DefaultTableModel medModel = new DefaultTableModel(
                new String[]{"Medicamento", "Cant.", "Dosis / Frecuencia", "Duración", "Indicaciones"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        if (prescriptionItems != null && !prescriptionItems.isEmpty()) {
            for (int i = 0; i < prescriptionItems.size(); i++) {
                PrescriptionItem p = prescriptionItems.get(i);
                String medName = "-";
                if (p.getMedication() != null) {
                    medName = p.getMedication().toString();
                }
                String notes = "-";
                if (p.getNotes() != null && !p.getNotes().trim().isEmpty()) {
                    notes = p.getNotes().trim();
                }
                medModel.addRow(new Object[]{
                    medName,
                    p.getQuantity(),
                    p.getDosage() + " / " + p.getFrequency(),
                    p.getDuration(),
                    notes
                });
            }
        } else {
            medModel.addRow(new Object[]{"Sin medicamentos recetados", "-", "-", "-", "-"});
        }

        JTable medTable = new JTable(medModel);
        UiStyleHelper.styleCleanTable(medTable);
        medTable.setRowHeight(32);
        JScrollPane medScroll = new JScrollPane(medTable);
        UiStyleHelper.styleTableScrollPane(medScroll);
        medScroll.setPreferredSize(new Dimension(0, 95));

        medsSection.add(medTitle, BorderLayout.NORTH);
        medsSection.add(medScroll, BorderLayout.CENTER);

        card.add(servicesSection, BorderLayout.NORTH);
        card.add(medsSection, BorderLayout.CENTER);
        return card;
    }
}
