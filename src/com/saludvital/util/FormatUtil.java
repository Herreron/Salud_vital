package com.saludvital.util;

import com.saludvital.dao.CatalogDAO;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Utilidades centralizadas de formato de fechas, horas, moneda y etiquetas de negocio
public class FormatUtil {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter TIME_24H_FMT = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter TIME_12H_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    public static final DateTimeFormatter DATETIME_12H_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    private FormatUtil() {
    }

    public static String formatCurrency(BigDecimal amount) {
        BigDecimal value = BigDecimal.ZERO;
        if (amount != null) {
            value = amount;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return "$" + df.format(value);
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DATE_FMT);
    }

    public static String formatTime24(LocalTime time) {
        if (time == null) {
            return "";
        }
        return time.format(TIME_24H_FMT);
    }

    public static String formatTime12(LocalTime time) {
        if (time == null) {
            return "";
        }
        return time.format(TIME_12H_FMT);
    }

    public static String formatDateTime12(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DATETIME_12H_FMT);
    }

    public static String formatPercentage(BigDecimal percentage) {
        if (percentage == null) {
            return "0%";
        }
        return percentage.stripTrailingZeros().toPlainString() + "%";
    }

    // Construye el detalle adicional de categoría (convenio con % o EPS) para banners de paciente
    public static String buildPatientCategoryDetail(Patient patient, CatalogDAO catalogDAO) {
        if (patient == null) {
            return "";
        }
        if (patient.getCategory() == PatientCategory.CORPORATE_AGREEMENT
                && patient.getAgreementId() != null && catalogDAO != null) {
            InsuranceAgreement ag = catalogDAO.findAgreementById(patient.getAgreementId());
            if (ag != null) {
                String pct = formatPercentage(ag.getDiscountPercentage());
                return ag.getCompanyName() + " - " + pct + " desc.";
            }
        } else if (patient.getCategory() == PatientCategory.AFFILIATED
                && patient.getInsurerName() != null) {
            return patient.getInsurerName();
        }
        return "";
    }
}
