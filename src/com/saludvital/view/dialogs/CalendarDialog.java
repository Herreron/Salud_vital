package com.saludvital.view.dialogs;

import com.formdev.flatlaf.FlatClientProperties;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Mini calendario modal para selección de fechas usando java.time.YearMonth y LocalDate
public class CalendarDialog extends JDialog {

    private static final String[] MONTH_NAMES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final String[] DAY_HEADERS = {
        "Lu", "Ma", "Mi", "Ju", "Vi", "S\u00e1", "Do"
    };

    private final boolean blockPastDates;
    private YearMonth displayedMonth;
    private LocalDate selectedDate;
    private LocalDate initialDate;

    private JLabel monthYearLabel;
    private JButton prevButton;
    private JPanel daysGridPanel;

    public CalendarDialog(Window owner, LocalDate initialDate, boolean blockPastDates) {
        super(owner, "Seleccionar fecha", ModalityType.APPLICATION_MODAL);
        this.blockPastDates = blockPastDates;
        this.selectedDate = null;

        LocalDate today = LocalDate.now();
        if (initialDate != null && (!blockPastDates || !initialDate.isBefore(today))) {
            this.initialDate = initialDate;
            this.displayedMonth = YearMonth.from(initialDate);
        } else {
            this.initialDate = null;
            this.displayedMonth = YearMonth.from(today);
        }

        initComponents();
        renderCalendarDays();
        ResourceManager.applyAppIcon(this);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 12, 14));

        // Encabezado con navegación de mes anterior y siguiente
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        prevButton = createNavButton("<");
        prevButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                YearMonth previous = displayedMonth.minusMonths(1);
                if (blockPastDates && previous.isBefore(YearMonth.now())) {
                    return;
                }
                displayedMonth = previous;
                renderCalendarDays();
            }
        });

        JButton nextButton = createNavButton(">");
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                displayedMonth = displayedMonth.plusMonths(1);
                renderCalendarDays();
            }
        });

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(ResourceManager.getBoldFont(16f));
        monthYearLabel.setForeground(UiStyleHelper.TEXT_DARK);

        header.add(prevButton, BorderLayout.WEST);
        header.add(monthYearLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        // Panel central con nombres de días y grilla de fechas
        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        centerPanel.setOpaque(false);

        JPanel weekHeader = new JPanel(new GridLayout(1, 7, 4, 0));
        weekHeader.setOpaque(false);
        for (int i = 0; i < DAY_HEADERS.length; i++) {
            JLabel dayHeader = new JLabel(DAY_HEADERS[i], SwingConstants.CENTER);
            dayHeader.setFont(ResourceManager.getBoldFont(12f));
            dayHeader.setForeground(UiStyleHelper.TEXT_MUTED);
            dayHeader.setPreferredSize(new Dimension(38, 22));
            weekHeader.add(dayHeader);
        }

        daysGridPanel = new JPanel(new GridLayout(6, 7, 5, 5));
        daysGridPanel.setOpaque(false);
        daysGridPanel.setPreferredSize(new Dimension(310, 230));

        centerPanel.add(weekHeader, BorderLayout.NORTH);
        centerPanel.add(daysGridPanel, BorderLayout.CENTER);

        // Pie con botones Hoy y Cancelar
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton todayButton = new JButton("Hoy");
        UiStyleHelper.styleSecondaryButton(todayButton);
        todayButton.setFont(ResourceManager.getBoldFont(13f));
        todayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedDate = LocalDate.now();
                dispose();
            }
        });

        JButton cancelButton = new JButton("Cancelar");
        UiStyleHelper.styleSecondaryButton(cancelButton);
        cancelButton.setFont(ResourceManager.getBoldFont(13f));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedDate = null;
                dispose();
            }
        });

        footer.add(todayButton);
        footer.add(cancelButton);

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(new Dimension(380, 430));
        setMinimumSize(new Dimension(380, 430));
        setMaximumSize(new Dimension(380, 430));
    }

    private JButton createNavButton(String symbol) {
        JButton button = new JButton(symbol);
        button.setFont(ResourceManager.getBoldFont(14f));
        button.setForeground(UiStyleHelper.PRIMARY_TEAL);
        button.setPreferredSize(new Dimension(32, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #F1F5F9;"
                + "hoverBackground: #D9F2F7;"
                + "borderWidth: 0;"
                + "focusWidth: 0;");
        return button;
    }

    private void renderCalendarDays() {
        int monthIndex = displayedMonth.getMonthValue() - 1;
        monthYearLabel.setText(MONTH_NAMES[monthIndex] + " " + displayedMonth.getYear());

        if (prevButton != null) {
            if (blockPastDates) {
                prevButton.setEnabled(displayedMonth.isAfter(YearMonth.now()));
            } else {
                prevButton.setEnabled(true);
            }
        }

        daysGridPanel.removeAll();
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int leadingBlanks = firstOfMonth.getDayOfWeek().getValue() - 1;
        int daysInMonth = displayedMonth.lengthOfMonth();

        for (int i = 0; i < leadingBlanks; i++) {
            daysGridPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            final LocalDate date = displayedMonth.atDay(day);
            boolean isPast = blockPastDates && date.isBefore(today);
            boolean isSelected = initialDate != null && date.equals(initialDate);
            boolean isToday = date.equals(today);

            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.setFont(ResourceManager.getRegularFont(13f));
            dayButton.setPreferredSize(new Dimension(40, 36));
            dayButton.setMinimumSize(new Dimension(40, 36));
            dayButton.setFocusPainted(false);

            if (isPast) {
                dayButton.setEnabled(false);
                dayButton.setToolTipText("Fecha pasada no disponible");
                dayButton.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10;"
                        + "background: #F1F5F9;"
                        + "disabledBackground: #F1F5F9;"
                        + "disabledText: #94A3B8;"
                        + "borderWidth: 0;");
            } else if (isSelected) {
                dayButton.setFont(ResourceManager.getBoldFont(13f));
                dayButton.setForeground(Color.WHITE);
                dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                dayButton.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10;"
                        + "background: #0E8FA3;"
                        + "hoverBackground: #0A7282;"
                        + "foreground: #FFFFFF;"
                        + "borderWidth: 0;");
            } else if (isToday) {
                dayButton.setFont(ResourceManager.getBoldFont(13f));
                dayButton.setForeground(UiStyleHelper.PRIMARY_TEAL);
                dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                dayButton.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10;"
                        + "background: #E6F6F9;"
                        + "hoverBackground: #D9F2F7;"
                        + "foreground: #0E8FA3;"
                        + "borderColor: #0E8FA3;"
                        + "borderWidth: 1;");
            } else {
                dayButton.setForeground(UiStyleHelper.TEXT_DARK);
                dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                dayButton.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10;"
                        + "background: #FFFFFF;"
                        + "hoverBackground: #D9F2F7;"
                        + "borderWidth: 0;");
            }

            if (!isPast) {
                dayButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        selectedDate = date;
                        dispose();
                    }
                });
            }

            daysGridPanel.add(dayButton);
        }

        int totalCells = leadingBlanks + daysInMonth;
        int remaining = 42 - totalCells;
        for (int i = 0; i < remaining; i++) {
            daysGridPanel.add(new JLabel(""));
        }

        daysGridPanel.revalidate();
        daysGridPanel.repaint();
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public static LocalDate showDialog(Window owner, LocalDate initialDate, boolean blockPastDates) {
        CalendarDialog dialog = new CalendarDialog(owner, initialDate, blockPastDates);
        dialog.setVisible(true);
        return dialog.getSelectedDate();
    }
}
