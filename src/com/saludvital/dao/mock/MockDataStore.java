package com.saludvital.dao.mock;

import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import com.saludvital.model.Employee;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import com.saludvital.model.Invoice;
import com.saludvital.model.InvoiceStatus;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.model.PaymentRecord;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.model.UserRole;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Almacén en memoria con datos realistas en español (sin SQL ni JDBC)
public class MockDataStore {

    private static MockDataStore instance;

    private final List<Employee> employees;
    private final List<Insurer> insurers;
    private final List<InsuranceAgreement> agreements;
    private final List<ClinicalSpecialty> specialties;
    private final List<ConsultationType> consultationTypes;
    private final List<AdditionalService> services;
    private final List<Medication> medications;
    private final List<Doctor> doctors;
    private final List<DoctorScheduleSlot> scheduleSlots;
    private final List<Patient> patients;
    private final List<Appointment> appointments;
    private final List<AppointmentServiceCharge> serviceCharges;
    private final List<PrescriptionItem> prescriptionItems;
    private final List<Invoice> invoices;
    private final List<PaymentRecord> paymentRecords;

    private int nextEmployeeId = 10;
    private int nextConsultationTypeId = 10;
    private int nextSpecialtyId = 10;
    private int nextInsurerId = 10;
    private int nextAgreementId = 10;
    private int nextServiceId = 10;
    private int nextMedicationId = 20;
    private int nextPrescriptionItemId = 50;
    private int nextDoctorId = 20;
    private int nextScheduleSlotId = 1;
    private int nextPatientId = 10;
    private int nextAppointmentId = 100;
    private int nextTurnSequence = 105;
    private int nextChargeId = 100;
    private int nextInvoiceId = 100;
    private int nextPaymentId = 100;

    private MockDataStore() {
        this.employees = new ArrayList<Employee>();
        this.insurers = new ArrayList<Insurer>();
        this.agreements = new ArrayList<InsuranceAgreement>();
        this.specialties = new ArrayList<ClinicalSpecialty>();
        this.consultationTypes = new ArrayList<ConsultationType>();
        this.services = new ArrayList<AdditionalService>();
        this.medications = new ArrayList<Medication>();
        this.doctors = new ArrayList<Doctor>();
        this.scheduleSlots = new ArrayList<DoctorScheduleSlot>();
        this.patients = new ArrayList<Patient>();
        this.appointments = new ArrayList<Appointment>();
        this.serviceCharges = new ArrayList<AppointmentServiceCharge>();
        this.prescriptionItems = new ArrayList<PrescriptionItem>();
        this.invoices = new ArrayList<Invoice>();
        this.paymentRecords = new ArrayList<PaymentRecord>();

        seedConsultationTypes();
        seedSpecialties();
        seedInsurers();
        seedAgreements();
        seedAdditionalServices();
        seedMedications();
        seedDoctors();
        seedEmployees();
        seedScheduleSlots();
        seedPatients();
        seedAppointments();
        seedChargesAndInvoices();
    }

    public static synchronized MockDataStore getInstance() {
        if (instance == null) {
            instance = new MockDataStore();
        }
        return instance;
    }

    private void seedConsultationTypes() {
        consultationTypes.add(new ConsultationType(1, "Consulta General",
                new BigDecimal("45000"), 30, "Valoración médica general integral", true));
        consultationTypes.add(new ConsultationType(2, "Consulta Especializada",
                new BigDecimal("95000"), 30, "Atención por médico especialista", true));
        consultationTypes.add(new ConsultationType(3, "Consulta Odontológica",
                new BigDecimal("70000"), 30, "Valoración y diagnóstico odontológico", true));
        consultationTypes.add(new ConsultationType(4, "Urgencias",
                new BigDecimal("120000"), 30, "Atención prioritaria de urgencias", true));
    }

    private void seedSpecialties() {
        specialties.add(new ClinicalSpecialty(1, "Medicina General",
                "Atención primaria y control preventivo", 1, true));
        specialties.add(new ClinicalSpecialty(2, "Cardiología",
                "Diagnóstico y seguimiento cardiovascular", 2, true));
        specialties.add(new ClinicalSpecialty(3, "Odontología",
                "Salud oral preventiva y correctiva", 3, true));
        specialties.add(new ClinicalSpecialty(4, "Pediatría",
                "Atención médica para niños y adolescentes", 2, true));
        specialties.add(new ClinicalSpecialty(5, "Urgencias",
                "Atención médica inmediata", 4, true));
        specialties.add(new ClinicalSpecialty(6, "Fisioterapia",
                "Rehabilitación física y terapia ocupacional", 2, true));
    }

    private void seedInsurers() {
        insurers.add(new Insurer(1, "EPS-SURA", "EPS Sura", new BigDecimal("85"), true));
        insurers.add(new Insurer(2, "NUEVA-EPS", "Nueva EPS", new BigDecimal("80"), true));
        insurers.add(new Insurer(3, "SANITAS", "Sanitas EPS", new BigDecimal("85"), true));
        insurers.add(new Insurer(4, "COOMEVA", "Coomeva MP", new BigDecimal("75"), true));
    }

    private void seedAgreements() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        InsuranceAgreement ag1 = new InsuranceAgreement(1, "TechValle S.A.S", "900123456-1",
                new BigDecimal("20"), start, end,
                "20% de descuento en consultas y exámenes de laboratorio", true);
        ag1.setContact("convenios@techvalle.com · 3102003040");
        agreements.add(ag1);

        InsuranceAgreement ag2 = new InsuranceAgreement(2, "Ingenio San Carlos", "891900123-4",
                new BigDecimal("15"), start, end,
                "15% de descuento en consultas generales y odontológicas", true);
        ag2.setContact("bienestar@sancarlos.com · 3124506070");
        agreements.add(ag2);

        InsuranceAgreement ag3 = new InsuranceAgreement(3, "Banco del Pacífico", "860456789-2",
                new BigDecimal("25"), start, end,
                "25% de descuento en todas las especialidades médicas", true);
        ag3.setContact("talento@bancopacifico.com · 3158009010");
        agreements.add(ag3);

        InsuranceAgreement ag4 = new InsuranceAgreement(4, "Alimentos del Cauca", "900887766-5",
                new BigDecimal("10"), start, end,
                "10% de descuento en consultas y vacunación", true);
        ag4.setContact("rrhh@alimentoscauca.com · 3183304455");
        agreements.add(ag4);
    }

    private void seedAdditionalServices() {
        services.add(new AdditionalService(1, "LAB-001", "Hemograma completo", "Laboratorio",
                new BigDecimal("35000"), "Análisis sanguíneo completo", true));
        services.add(new AdditionalService(2, "RX-002", "Rayos X de tórax", "Imágenes",
                new BigDecimal("65000"), "Radiografía digital PA y lateral", true));
        services.add(new AdditionalService(3, "FIS-003", "Sesión de fisioterapia", "Fisioterapia",
                new BigDecimal("50000"), "Sesión terapéutica de 45 minutos", true));
        services.add(new AdditionalService(4, "VAC-004", "Vacuna influenza", "Vacunación",
                new BigDecimal("42000"), "Dosis estacional con carné", true));
        services.add(new AdditionalService(5, "CAR-005", "Electrocardiograma", "Diagnóstico",
                new BigDecimal("58000"), "ECG de reposo de 12 derivaciones", true));
        services.add(new AdditionalService(6, "ODO-006", "Limpieza dental", "Odontología",
                new BigDecimal("60000"), "Profilaxis y aplicación de flúor", true));
        services.add(new AdditionalService(7, "LAB-007", "Perfil lipídico", "Laboratorio",
                new BigDecimal("49000"), "Colesterol total, HDL, LDL y triglicéridos", true));
    }

    private void seedMedications() {
        medications.add(new Medication(1, "Ibuprofeno", "400 mg", "Tableta", "Oral",
                "Antiinflamatorio no esteroideo para dolor leve a moderado",
                new BigDecimal("4500"), true));
        medications.add(new Medication(2, "Acetaminofén", "500 mg", "Tableta", "Oral",
                "Analgésico y antipirético de uso general",
                new BigDecimal("3000"), true));
        medications.add(new Medication(3, "Amoxicilina", "500 mg", "Cápsula", "Oral",
                "Antibiótico betalactámico de amplio espectro",
                new BigDecimal("12000"), true));
        medications.add(new Medication(4, "Losartán", "50 mg", "Tableta", "Oral",
                "Antihipertensivo antagonista de receptores de angiotensina II",
                new BigDecimal("8500"), true));
        medications.add(new Medication(5, "Omeprazol", "20 mg", "Cápsula", "Oral",
                "Inhibidor de bomba de protones para protección gástrica",
                new BigDecimal("6000"), true));
        medications.add(new Medication(6, "Loratadina", "10 mg", "Tableta", "Oral",
                "Antihistamínico de segunda generación no sedante",
                new BigDecimal("5000"), true));
        medications.add(new Medication(7, "Salbutamol", "100 mcg", "Inhalador", "Inhalatoria",
                "Broncodilatador de acción corta para crisis asmáticas",
                new BigDecimal("24000"), true));
        medications.add(new Medication(8, "Diclofenaco sódico", "75 mg/3 mL", "Ampolla", "Intramuscular",
                "Analgésico y antiinflamatorio parenteral",
                new BigDecimal("9500"), true));
    }

    private void seedDoctors() {
        doctors.add(new Doctor(1, "CC", "16700101", "Dr. Gerardo Ordóñez",
                "g.ordonez@saludvital.com", "3104001001", true, 1,
                "Medicina General", "RM-10421", "Consultorio 101", true));
        doctors.add(new Doctor(2, "CC", "66700102", "Dra. Elena Manrique",
                "e.manrique@saludvital.com", "3104001002", true, 1,
                "Medicina General", "RM-10538", "Consultorio 102", true));
        doctors.add(new Doctor(3, "CC", "16700103", "Dr. Andrés Salcedo",
                "a.salcedo@saludvital.com", "3104001003", true, 2,
                "Cardiología", "RM-20114", "Consultorio 201", true));
        doctors.add(new Doctor(4, "CC", "66700104", "Dra. Sofía Restrepo",
                "s.restrepo@saludvital.com", "3104001004", true, 3,
                "Odontología", "RM-30812", "Consultorio 301", true));
        doctors.add(new Doctor(5, "CC", "16700105", "Dr. Julián Ospina",
                "j.ospina@saludvital.com", "3104001005", true, 4,
                "Pediatría", "RM-40129", "Consultorio 105", true));
        doctors.add(new Doctor(6, "CC", "66700106", "Dra. Valeria Quintero",
                "v.quintero@saludvital.com", "3104001006", true, 5,
                "Urgencias", "RM-50901", "Consultorio 001", true));
        doctors.add(new Doctor(7, "CC", "16700107", "Dr. Mauricio León",
                "m.leon@saludvital.com", "3104001007", true, 6,
                "Fisioterapia", "RM-60215", "Sala Terapia 1", true));
    }

    private void seedEmployees() {
        employees.add(new Employee(1, "CC", "11120001", "Dra. Patricia Vega",
                "director@saludvital.com", "3115001001", true,
                "director", "dir123", UserRole.DIRECTOR, null, null,
                "Dirección General", LocalDate.of(2020, 2, 10), null));

        employees.add(new Employee(2, "CC", "11120002", "Carlos Méndez",
                "admin@saludvital.com", "3115001002", true,
                "admin", "admin123", UserRole.ADMINISTRATOR, 1, "Dra. Patricia Vega",
                "Administración", LocalDate.of(2021, 5, 15), null));

        Employee e3 = new Employee(3, "CC", "11120003", "Camila Rios",
                "camila.rios@saludvital.com", "3115001003", true,
                "camila.rios", "1234", UserRole.RECEPTIONIST, 2, "Carlos Méndez",
                "Recepción", LocalDate.of(2023, 3, 1), null);
        e3.setWorkShift("Mañana");
        employees.add(e3);

        Employee e4 = new Employee(4, "CC", "16700101", "Dr. Gerardo Ordóñez",
                "g.ordonez@saludvital.com", "3104001001", true,
                "gerardo.ordonez", "1234", UserRole.DOCTOR, 1, "Dra. Patricia Vega",
                "Medicina General", LocalDate.of(2021, 8, 20), 1);
        e4.setMedicalLicense("RM-10421");
        employees.add(e4);

        Employee e5 = new Employee(5, "CC", "66700102", "Dra. Elena Manrique",
                "e.manrique@saludvital.com", "3104001002", true,
                "elena.manrique", "1234", UserRole.DOCTOR, 1, "Dra. Patricia Vega",
                "Medicina General", LocalDate.of(2022, 1, 12), 2);
        e5.setMedicalLicense("RM-10538");
        employees.add(e5);
    }

    private void seedScheduleSlots() {
        for (int d = 0; d < doctors.size(); d++) {
            generateScheduleSlotsForDoctor(doctors.get(d));
        }
    }

    public void generateScheduleSlotsForDoctor(Doctor doctor) {
        if (doctor == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        int[] hourValues = {8, 9, 10, 11, 14, 15, 16, 17};
        for (int dayOffset = 0; dayOffset <= 14; dayOffset++) {
            LocalDate date = today.plusDays(dayOffset);
            for (int h = 0; h < hourValues.length; h++) {
                int hour = hourValues[h];
                LocalTime t1 = LocalTime.of(hour, 0);
                LocalTime t2 = LocalTime.of(hour, 30);

                scheduleSlots.add(new DoctorScheduleSlot(
                        nextScheduleSlotId,
                        doctor.getId(),
                        doctor.getName(),
                        doctor.getSpecialtyId(),
                        doctor.getSpecialtyName(),
                        date,
                        t1,
                        t1.plusMinutes(30),
                        doctor.getConsultationRoom(),
                        true
                ));
                nextScheduleSlotId = nextScheduleSlotId + 1;

                scheduleSlots.add(new DoctorScheduleSlot(
                        nextScheduleSlotId,
                        doctor.getId(),
                        doctor.getName(),
                        doctor.getSpecialtyId(),
                        doctor.getSpecialtyName(),
                        date,
                        t2,
                        t2.plusMinutes(30),
                        doctor.getConsultationRoom(),
                        true
                ));
                nextScheduleSlotId = nextScheduleSlotId + 1;
            }
        }
    }

    private void seedPatients() {
        patients.add(new Patient(
                1, "CC", "12345678", "Maria Fernanda Lopez Benitez",
                "marfer@gmail.com", "555555", true,
                LocalDate.of(1994, 7, 18), "Calle 25 # 14-30, Tuluá",
                PatientCategory.CORPORATE_AGREEMENT,
                null, null, null, null,
                1, "TechValle S.A.S", "TV-4021",
                "HC-2026-0001", null
        ));

        patients.add(new Patient(
                2, "CC", "98765432", "Jorge Alejandro Ramirez",
                "jorge.ramirez@correo.com", "3125551020", true,
                LocalDate.of(1985, 3, 22), "Carrera 30 # 18-09, Tuluá",
                PatientCategory.AFFILIATED,
                1, "EPS Sura", "Cotizante", "Activo",
                null, null, null,
                "HC-2026-0002", null
        ));

        patients.add(new Patient(
                3, "CC", "1113456789", "Laura Catalina Gomez",
                "laura.gomez@correo.com", "3158882233", true,
                LocalDate.of(1998, 11, 5), "Avenida Cali # 40-12, Tuluá",
                PatientCategory.PRIVATE,
                null, null, null, null,
                null, null, null,
                "HC-2026-0003", null
        ));

        patients.add(new Patient(
                4, "TI", "1098765432", "Samuel Esteban Morales",
                "acudiente.morales@correo.com", "3187774455", true,
                LocalDate.of(2014, 9, 10), "Calle 12 # 8-45, Tuluá",
                PatientCategory.AFFILIATED,
                2, "Nueva EPS", "Beneficiario", "Activo",
                null, null, null,
                "HC-2026-0004", 2
        ));

        patients.add(new Patient(
                5, "CE", "789456", "Ana Sofia Herrera",
                "ana.herrera@correo.com", "3206667788", true,
                LocalDate.of(1990, 1, 28), "Carrera 22 # 27-50, Tuluá",
                PatientCategory.CORPORATE_AGREEMENT,
                null, null, null, null,
                3, "Banco del Pacífico", "BP-0912",
                "HC-2026-0005", null
        ));
    }

    private void seedAppointments() {
        LocalDate today = LocalDate.now();

        // Citas futuras PROGRAMADA (> 6 horas) para Maria Fernanda Lopez Benitez
        Appointment a1 = createSeedAppointment(1, "C-101", patients.get(0), doctors.get(0),
                today.plusDays(1), LocalTime.of(15, 0), AppointmentStatus.PROGRAMADA, false,
                new BigDecimal("45000"), new BigDecimal("9000"), new BigDecimal("36000"),
                "Control anual de medicina general", null);
        appointments.add(a1);
        occupySlot(doctors.get(0).getId(), today.plusDays(1), LocalTime.of(15, 0), a1);

        Appointment a2 = createSeedAppointment(2, "C-102", patients.get(0), doctors.get(1),
                today.plusDays(2), LocalTime.of(15, 30), AppointmentStatus.PROGRAMADA, false,
                new BigDecimal("45000"), new BigDecimal("9000"), new BigDecimal("36000"),
                "Revisión de exámenes de laboratorio", null);
        appointments.add(a2);
        occupySlot(doctors.get(1).getId(), today.plusDays(2), LocalTime.of(15, 30), a2);

        Appointment a3 = createSeedAppointment(3, "C-103", patients.get(0), doctors.get(3),
                today.plusDays(3), LocalTime.of(10, 0), AppointmentStatus.PROGRAMADA, false,
                new BigDecimal("70000"), new BigDecimal("14000"), new BigDecimal("56000"),
                "Valoración odontológica preventiva", null);
        appointments.add(a3);
        occupySlot(doctors.get(3).getId(), today.plusDays(3), LocalTime.of(10, 0), a3);

        // Cita hoy próxima para probar registro de llegada y regla de 6 horas
        LocalTime soonTime = LocalTime.of(LocalTime.now().getHour(), 0).plusHours(2);
        if (soonTime.isAfter(LocalTime.of(17, 0)) || soonTime.isBefore(LocalTime.of(8, 0))) {
            soonTime = LocalTime.of(16, 0);
        }
        Appointment a4 = createSeedAppointment(4, "C-104", patients.get(0), doctors.get(0),
                today, soonTime, AppointmentStatus.PROGRAMADA, false,
                new BigDecimal("45000"), new BigDecimal("9000"), new BigDecimal("36000"),
                "Cita del día para control", null);
        appointments.add(a4);
        occupySlot(doctors.get(0).getId(), today, soonTime, a4);

        // Cita ya FINALIZADA de Maria Fernanda
        Appointment a5 = createSeedAppointment(5, "C-090", patients.get(0), doctors.get(2),
                today.minusDays(5), LocalTime.of(9, 0), AppointmentStatus.FINALIZADA, false,
                new BigDecimal("95000"), new BigDecimal("19000"), new BigDecimal("76000"),
                "Valoración cardiológica inicial", LocalDateTime.of(today.minusDays(5), LocalTime.of(8, 50)));
        a5.setClinicalEvaluation("Ritmo sinusal normal. Se solicita hemograma y electrocardiograma de control.");
        appointments.add(a5);

        // Cita FINALIZADA del Dr. Gerardo Ordóñez para historial de atenciones
        Appointment a8 = createSeedAppointment(8, "C-088", patients.get(1), doctors.get(0),
                today.minusDays(2), LocalTime.of(8, 30), AppointmentStatus.FINALIZADA, false,
                new BigDecimal("45000"), new BigDecimal("38250"), new BigDecimal("6750"),
                "Control de tensión arterial", LocalDateTime.of(today.minusDays(2), LocalTime.of(8, 22)));
        a8.setClinicalEvaluation("Paciente estable, TA 120/80 mmHg. Continuar manejo preventivo y hábitos saludables.");
        appointments.add(a8);

        // Cita EN_ESPERA de Jorge Alejandro (ya registró llegada en recepción)
        Appointment a6 = createSeedAppointment(6, "C-095", patients.get(1), doctors.get(0),
                today, LocalTime.of(10, 0), AppointmentStatus.EN_ESPERA, false,
                new BigDecimal("45000"), new BigDecimal("38250"), new BigDecimal("6750"),
                "Paciente en sala de espera", LocalDateTime.of(today, LocalTime.of(9, 52)));
        appointments.add(a6);
        occupySlot(doctors.get(0).getId(), today, LocalTime.of(10, 0), a6);

        // Cita CANCELADA de Laura Catalina
        Appointment a7 = createSeedAppointment(7, "C-096", patients.get(2), doctors.get(3),
                today.minusDays(2), LocalTime.of(14, 0), AppointmentStatus.CANCELADA, false,
                new BigDecimal("70000"), BigDecimal.ZERO, new BigDecimal("70000"),
                "Cancelada por motivo laboral", null);
        appointments.add(a7);

        // Cita FINALIZADA de ayer para Maria Fernanda (respalda factura FV-2026-0003)
        Appointment a9 = createSeedAppointment(9, "C-099", patients.get(0), doctors.get(0),
                today.minusDays(1), LocalTime.of(11, 0), AppointmentStatus.FINALIZADA, false,
                new BigDecimal("45000"), new BigDecimal("9000"), new BigDecimal("36000"),
                "Control integral preventivo", LocalDateTime.of(today.minusDays(1), LocalTime.of(10, 50)));
        a9.setClinicalEvaluation("Chequeo preventivo completo. Se ordena perfil lipídico, rayos X y profilaxis.");
        appointments.add(a9);
    }

    private Appointment createSeedAppointment(int id, String turnNumber, Patient patient, Doctor doctor,
                                              LocalDate date, LocalTime startTime, AppointmentStatus status,
                                              boolean walkIn, BigDecimal baseCost, BigDecimal discount,
                                              BigDecimal totalCost, String notes, LocalDateTime arrivalTime) {
        ClinicalSpecialty specialty = findSpecialty(doctor.getSpecialtyId());
        ConsultationType type = findConsultationType(specialty.getDefaultConsultationTypeId());
        return new Appointment(
                id, turnNumber, patient.getId(),
                patient.getDocumentType() + " " + patient.getDocumentNumber(),
                patient.getName(), doctor.getId(), doctor.getName(),
                doctor.getSpecialtyId(), doctor.getSpecialtyName(),
                type.getId(), type.getName(), null,
                date, startTime, startTime.plusMinutes(30),
                status, walkIn, baseCost, discount, totalCost, notes, arrivalTime
        );
    }

    private void occupySlot(int doctorId, LocalDate date, LocalTime startTime, Appointment appointment) {
        for (int i = 0; i < scheduleSlots.size(); i++) {
            DoctorScheduleSlot slot = scheduleSlots.get(i);
            if (slot.getDoctorId() == doctorId && slot.getDate().equals(date)
                    && slot.getStartTime().equals(startTime)) {
                slot.setAvailable(false);
                appointment.setScheduleSlotId(slot.getId());
                return;
            }
        }
    }

    private void seedChargesAndInvoices() {
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(5);

        AppointmentServiceCharge c1 = new AppointmentServiceCharge(
                1, 5, 1, 1, "Hemograma completo", 1,
                new BigDecimal("35000"), new BigDecimal("35000"),
                lastWeek.plusMinutes(30), "Ordenado por cardiología"
        );
        AppointmentServiceCharge c2 = new AppointmentServiceCharge(
                2, 5, 1, 5, "Electrocardiograma", 1,
                new BigDecimal("58000"), new BigDecimal("58000"),
                lastWeek.plusMinutes(45), "Estudio de control"
        );
        AppointmentServiceCharge c3 = new AppointmentServiceCharge(
                3, 6, 2, 2, "Rayos X de tórax", 1,
                new BigDecimal("65000"), new BigDecimal("65000"),
                LocalDateTime.now().minusMinutes(20), "En toma de imagen"
        );
        serviceCharges.add(c1);
        serviceCharges.add(c2);
        serviceCharges.add(c3);

        // Factura PARCIAL de Maria Fernanda (tiene saldo pendiente para mostrar en ficha)
        Invoice inv1 = new Invoice(
                1, "FV-2026-0001", 5, 1, "CC 12345678", "Maria Fernanda Lopez Benitez",
                lastWeek.plusHours(1), new BigDecimal("95000"), new BigDecimal("93000"),
                new BigDecimal("19000"), new BigDecimal("169000"),
                new BigDecimal("100000"), new BigDecimal("69000"),
                InvoiceStatus.PARCIAL, "Tarjeta débito"
        );
        inv1.getItems().add(c1);
        inv1.getItems().add(c2);
        PaymentRecord pay1 = new PaymentRecord(1, 1, lastWeek.plusHours(1),
                new BigDecimal("100000"), "Tarjeta débito", "TX-88412", "Camila Rios");
        paymentRecords.add(pay1);
        inv1.getPayments().add(pay1);
        invoices.add(inv1);

        // Factura PENDIENTE de Jorge Alejandro (consulta bruta $45.000 - desc. EPS $38.250 = $6.750 + $65.000 = $71.750)
        Invoice inv2 = new Invoice(
                2, "FV-2026-0002", 6, 2, "CC 98765432", "Jorge Alejandro Ramirez",
                LocalDateTime.now().minusMinutes(10), new BigDecimal("45000"),
                new BigDecimal("65000"), new BigDecimal("38250"), new BigDecimal("71750"),
                BigDecimal.ZERO, new BigDecimal("71750"),
                InvoiceStatus.PENDIENTE, "Pendiente"
        );
        inv2.getItems().add(c3);
        invoices.add(inv2);

        // Factura PENDIENTE de Maria Fernanda por $210.000 asociada a la cita FINALIZADA #9
        AppointmentServiceCharge c4 = new AppointmentServiceCharge(
                4, 9, 1, 6, "Limpieza dental", 1,
                new BigDecimal("60000"), new BigDecimal("60000"),
                LocalDateTime.now().minusDays(1), "Profilaxis recomendada"
        );
        AppointmentServiceCharge c5 = new AppointmentServiceCharge(
                5, 9, 1, 2, "Rayos X de tórax", 1,
                new BigDecimal("65000"), new BigDecimal("65000"),
                LocalDateTime.now().minusDays(1), "Control preventivo"
        );
        AppointmentServiceCharge c6 = new AppointmentServiceCharge(
                6, 9, 1, 7, "Perfil lipídico", 1,
                new BigDecimal("49000"), new BigDecimal("49000"),
                LocalDateTime.now().minusDays(1), "Examen de laboratorio"
        );
        serviceCharges.add(c4);
        serviceCharges.add(c5);
        serviceCharges.add(c6);

        Invoice inv3 = new Invoice(
                3, "FV-2026-0003", 9, 1, "CC 12345678", "Maria Fernanda Lopez Benitez",
                LocalDateTime.now().minusDays(1), new BigDecimal("45000"),
                new BigDecimal("174000"), new BigDecimal("9000"), new BigDecimal("210000"),
                BigDecimal.ZERO, new BigDecimal("210000"),
                InvoiceStatus.PENDIENTE, "Pendiente"
        );
        inv3.getItems().add(c4);
        inv3.getItems().add(c5);
        inv3.getItems().add(c6);
        invoices.add(inv3);

        // Factura PAGADA de Maria Fernanda
        AppointmentServiceCharge c7 = new AppointmentServiceCharge(
                7, 3, 1, 6, "Limpieza dental", 1,
                new BigDecimal("60000"), new BigDecimal("60000"),
                LocalDateTime.now().minusDays(3), "Profilaxis y flúor"
        );
        serviceCharges.add(c7);

        Invoice inv4 = new Invoice(
                4, "FV-2026-0004", 3, 1, "CC 12345678", "Maria Fernanda Lopez Benitez",
                LocalDateTime.now().minusDays(3), new BigDecimal("70000"),
                new BigDecimal("60000"), new BigDecimal("14000"), new BigDecimal("116000"),
                new BigDecimal("116000"), BigDecimal.ZERO,
                InvoiceStatus.PAGADA, "Transferencia"
        );
        inv4.getItems().add(c7);
        PaymentRecord pay2 = new PaymentRecord(2, 4, LocalDateTime.now().minusDays(3),
                new BigDecimal("116000"), "Transferencia", "TR-55102", "Camila Rios");
        paymentRecords.add(pay2);
        inv4.getPayments().add(pay2);
        invoices.add(inv4);

        // Receta de ejemplo para la cita FINALIZADA #8 (Dr. Gerardo Ordóñez) + Factura pendiente
        PrescriptionItem p1 = new PrescriptionItem(
                1, 8, medications.get(3), 2, "1 tableta", "Cada 24 horas", "30 días",
                "Tomar en ayunas y controlar presión arterial"
        );
        PrescriptionItem p2 = new PrescriptionItem(
                2, 8, medications.get(1), 1, "1 tableta", "Cada 8 horas", "5 días",
                "Solo en caso de cefalea"
        );
        prescriptionItems.add(p1);
        prescriptionItems.add(p2);

        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId() == 8) {
                appointments.get(i).getPrescriptionItems().add(p1);
                appointments.get(i).getPrescriptionItems().add(p2);
                break;
            }
        }

        // Subtotal medicamentos: 2*8500 + 1*3000 = 20000; consulta neta = 6750 -> total 26750
        Invoice inv5 = new Invoice(
                5, "FV-2026-0005", 8, 2, "CC 98765432", "Jorge Alejandro Ramirez",
                LocalDateTime.now().minusDays(2), new BigDecimal("45000"),
                BigDecimal.ZERO, new BigDecimal("38250"), new BigDecimal("26750"),
                BigDecimal.ZERO, new BigDecimal("26750"),
                InvoiceStatus.PENDIENTE, "Pendiente"
        );
        inv5.setMedicationsSubtotal(new BigDecimal("20000"));
        inv5.getPrescriptionItems().add(p1);
        inv5.getPrescriptionItems().add(p2);
        invoices.add(inv5);
    }

    private ClinicalSpecialty findSpecialty(int id) {
        for (int i = 0; i < specialties.size(); i++) {
            if (specialties.get(i).getId() == id) {
                return specialties.get(i);
            }
        }
        return specialties.get(0);
    }

    private ConsultationType findConsultationType(int id) {
        for (int i = 0; i < consultationTypes.size(); i++) {
            if (consultationTypes.get(i).getId() == id) {
                return consultationTypes.get(i);
            }
        }
        return consultationTypes.get(0);
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public List<Insurer> getInsurers() {
        return insurers;
    }

    public List<InsuranceAgreement> getAgreements() {
        return agreements;
    }

    public List<ClinicalSpecialty> getSpecialties() {
        return specialties;
    }

    public List<ConsultationType> getConsultationTypes() {
        return consultationTypes;
    }

    public List<AdditionalService> getServices() {
        return services;
    }

    public List<Medication> getMedications() {
        return medications;
    }

    public List<PrescriptionItem> getPrescriptionItems() {
        return prescriptionItems;
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public List<DoctorScheduleSlot> getScheduleSlots() {
        return scheduleSlots;
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public List<AppointmentServiceCharge> getServiceCharges() {
        return serviceCharges;
    }

    public List<Invoice> getInvoices() {
        return invoices;
    }

    public List<PaymentRecord> getPaymentRecords() {
        return paymentRecords;
    }

    public int nextEmployeeId() {
        int id = nextEmployeeId;
        nextEmployeeId = nextEmployeeId + 1;
        return id;
    }

    public int nextConsultationTypeId() {
        int id = nextConsultationTypeId;
        nextConsultationTypeId = nextConsultationTypeId + 1;
        return id;
    }

    public int nextSpecialtyId() {
        int id = nextSpecialtyId;
        nextSpecialtyId = nextSpecialtyId + 1;
        return id;
    }

    public int nextInsurerId() {
        int id = nextInsurerId;
        nextInsurerId = nextInsurerId + 1;
        return id;
    }

    public int nextAgreementId() {
        int id = nextAgreementId;
        nextAgreementId = nextAgreementId + 1;
        return id;
    }

    public int nextServiceId() {
        int id = nextServiceId;
        nextServiceId = nextServiceId + 1;
        return id;
    }

    public int nextMedicationId() {
        int id = nextMedicationId;
        nextMedicationId = nextMedicationId + 1;
        return id;
    }

    public int nextPrescriptionItemId() {
        int id = nextPrescriptionItemId;
        nextPrescriptionItemId = nextPrescriptionItemId + 1;
        return id;
    }

    public int nextDoctorId() {
        int id = nextDoctorId;
        nextDoctorId = nextDoctorId + 1;
        return id;
    }

    public int nextPatientId() {
        int id = nextPatientId;
        nextPatientId = nextPatientId + 1;
        return id;
    }

    public int nextAppointmentId() {
        int id = nextAppointmentId;
        nextAppointmentId = nextAppointmentId + 1;
        return id;
    }

    public String nextTurnNumber(boolean walkIn) {
        int num = nextTurnSequence;
        nextTurnSequence = nextTurnSequence + 1;
        if (walkIn) {
            return "U-" + num;
        }
        return "C-" + num;
    }

    public int nextChargeId() {
        int id = nextChargeId;
        nextChargeId = nextChargeId + 1;
        return id;
    }

    public int nextInvoiceId() {
        int id = nextInvoiceId;
        nextInvoiceId = nextInvoiceId + 1;
        return id;
    }

    public int nextPaymentId() {
        int id = nextPaymentId;
        nextPaymentId = nextPaymentId + 1;
        return id;
    }
}
