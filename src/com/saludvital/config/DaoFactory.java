package com.saludvital.config;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ReportDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.dao.UserDAO;
import com.saludvital.dao.jdbc.JdbcAppointmentDAO;
import com.saludvital.dao.jdbc.JdbcCatalogDAO;
import com.saludvital.dao.jdbc.JdbcDoctorDAO;
import com.saludvital.dao.jdbc.JdbcInvoiceDAO;
import com.saludvital.dao.jdbc.JdbcMedicationDAO;
import com.saludvital.dao.jdbc.JdbcPatientDAO;
import com.saludvital.dao.jdbc.JdbcReportDAO;
import com.saludvital.dao.jdbc.JdbcServiceDAO;
import com.saludvital.dao.jdbc.JdbcUserDAO;
import com.saludvital.dao.mock.MockAppointmentDAO;
import com.saludvital.dao.mock.MockCatalogDAO;
import com.saludvital.dao.mock.MockDoctorDAO;
import com.saludvital.dao.mock.MockInvoiceDAO;
import com.saludvital.dao.mock.MockMedicationDAO;
import com.saludvital.dao.mock.MockPatientDAO;
import com.saludvital.dao.mock.MockReportDAO;
import com.saludvital.dao.mock.MockServiceDAO;
import com.saludvital.dao.mock.MockUserDAO;

// Fábrica centralizada para alternar entre implementaciones mock en memoria y JDBC
public class DaoFactory {

    // Cambiar a false si se requiere volver temporalmente a los datos mock en memoria
    private static final boolean USE_JDBC = true;

    private DaoFactory() {
    }

    public static boolean isUsingJdbc() {
        return USE_JDBC;
    }

    public static UserDAO createUserDAO() {
        if (USE_JDBC) {
            return new JdbcUserDAO();
        }
        return new MockUserDAO();
    }

    public static PatientDAO createPatientDAO() {
        if (USE_JDBC) {
            return new JdbcPatientDAO();
        }
        return new MockPatientDAO();
    }

    public static CatalogDAO createCatalogDAO() {
        if (USE_JDBC) {
            return new JdbcCatalogDAO();
        }
        return new MockCatalogDAO();
    }

    public static DoctorDAO createDoctorDAO() {
        if (USE_JDBC) {
            return new JdbcDoctorDAO();
        }
        return new MockDoctorDAO();
    }

    public static AppointmentDAO createAppointmentDAO() {
        if (USE_JDBC) {
            return new JdbcAppointmentDAO();
        }
        return new MockAppointmentDAO();
    }

    public static ServiceDAO createServiceDAO() {
        if (USE_JDBC) {
            return new JdbcServiceDAO();
        }
        return new MockServiceDAO();
    }

    public static MedicationDAO createMedicationDAO() {
        if (USE_JDBC) {
            return new JdbcMedicationDAO();
        }
        return new MockMedicationDAO();
    }

    public static InvoiceDAO createInvoiceDAO() {
        if (USE_JDBC) {
            return new JdbcInvoiceDAO();
        }
        return new MockInvoiceDAO();
    }

    public static ReportDAO createReportDAO() {
        if (USE_JDBC) {
            return new JdbcReportDAO();
        }
        return new MockReportDAO();
    }
}
