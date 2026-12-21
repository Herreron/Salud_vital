package com.saludvital.dao;

import com.saludvital.model.Employee;
import com.saludvital.model.UserRole;
import java.util.List;

// Contrato para validar credenciales y gestionar empleados y roles
public interface UserDAO {

    Employee authenticate(String username, String password);

    List<Employee> findAllEmployees();

    Employee findById(int id);

    Employee findByUsername(String username);

    List<Employee> findByRole(UserRole role);

    Employee saveEmployee(Employee employee);

    void updateEmployee(Employee employee);

    void deleteEmployee(int id);
}
