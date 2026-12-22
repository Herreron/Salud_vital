package com.saludvital.util;

import com.saludvital.dao.CatalogDAO;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.model.PrescriptionItem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// Reglas centralizadas para cálculo de tarifas, descuentos, subtotales y saldos pendientes
public class PricingUtil {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private PricingUtil() {
    }

    // Retorna arreglo [valorBase, descuento, totalNetoConsulta]
    public static BigDecimal[] calculateConsultationCosts(ConsultationType type, Patient patient,
                                                          CatalogDAO catalogDAO) {
        BigDecimal base = BigDecimal.ZERO;
        if (type != null && type.getBaseCost() != null) {
            base = type.getBaseCost();
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (patient != null && catalogDAO != null) {
            if (patient.getCategory() == PatientCategory.CORPORATE_AGREEMENT
                    && patient.getAgreementId() != null) {
                InsuranceAgreement ag = catalogDAO.findAgreementById(patient.getAgreementId());
                if (ag != null && ag.getDiscountPercentage() != null) {
                    discount = base.multiply(ag.getDiscountPercentage())
                            .divide(ONE_HUNDRED, 0, RoundingMode.HALF_UP);
                }
            } else if (patient.getCategory() == PatientCategory.AFFILIATED
                    && patient.getInsurerId() != null) {
                Insurer ins = catalogDAO.findInsurerById(patient.getInsurerId());
                if (ins != null && ins.getCopayPercentage() != null) {
                    BigDecimal copayPct = ins.getCopayPercentage();
                    if (copayPct.compareTo(BigDecimal.ZERO) < 0) {
                        copayPct = BigDecimal.ZERO;
                    } else if (copayPct.compareTo(ONE_HUNDRED) > 0) {
                        copayPct = ONE_HUNDRED;
                    }
                    // El porcentaje de copago es lo que paga el paciente; la EPS cubre la diferencia
                    BigDecimal patientCopay = base.multiply(copayPct)
                            .divide(ONE_HUNDRED, 0, RoundingMode.HALF_UP);
                    discount = base.subtract(patientCopay);
                    if (discount.compareTo(BigDecimal.ZERO) < 0) {
                        discount = BigDecimal.ZERO;
                    }
                }
            }
        }

        BigDecimal net = calculateNetConsultation(base, discount);
        return new BigDecimal[]{base, discount, net};
    }

    public static BigDecimal calculateNetConsultation(BigDecimal baseCost, BigDecimal discountAmount) {
        BigDecimal safeBase = ValidationUtil.safeAmount(baseCost);
        BigDecimal safeDiscount = ValidationUtil.safeAmount(discountAmount);
        BigDecimal net = safeBase.subtract(safeDiscount);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return net;
    }

    public static BigDecimal calculateServicesSubtotal(List<AppointmentServiceCharge> charges) {
        BigDecimal subtotal = BigDecimal.ZERO;
        if (charges == null) {
            return subtotal;
        }
        for (int i = 0; i < charges.size(); i++) {
            AppointmentServiceCharge charge = charges.get(i);
            if (charge != null) {
                subtotal = subtotal.add(ValidationUtil.safeAmount(charge.getSubtotal()));
            }
        }
        return subtotal;
    }

    public static BigDecimal calculateMedicationsSubtotal(List<PrescriptionItem> prescriptions) {
        BigDecimal subtotal = BigDecimal.ZERO;
        if (prescriptions == null) {
            return subtotal;
        }
        for (int i = 0; i < prescriptions.size(); i++) {
            PrescriptionItem item = prescriptions.get(i);
            if (item != null) {
                subtotal = subtotal.add(ValidationUtil.safeAmount(item.getSubtotal()));
            }
        }
        return subtotal;
    }

    public static BigDecimal calculatePendingBalance(BigDecimal totalAmount, BigDecimal paidAmount) {
        BigDecimal safeTotal = ValidationUtil.safeAmount(totalAmount);
        BigDecimal safePaid = ValidationUtil.safeAmount(paidAmount);
        BigDecimal pending = safeTotal.subtract(safePaid);
        if (pending.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return pending;
    }
}
