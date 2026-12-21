package com.saludvital.dao.mock;

import com.saludvital.dao.UserDAO;
import com.saludvital.model.Employee;
import com.saludvital.model.UserRole;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de UserDAO
public class MockUserDAO implements UserDAO {

    private final MockDataStore store;

    public MockUserDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public Employee authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String normalized = username.trim().toLowerCase();
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (emp.isActive() && emp.getPassword().equals(password)) {
                boolean matchUser = emp.getUsername() != null
                        && emp.getUsername().toLowerCase().equals(normalized);
                boolean matchEmail = emp.getEmail() != null
                        && emp.getEmail().toLowerCase().equals(normalized);
                if (matchUser || matchEmail) {
                    return emp;
                }
            }
        }
        return null;
    }

    @Override
    public List<Employee> findAllEmployees() {
        return new ArrayList<Employee>(store.getEmployees());
    }

    @Override
    public Employee findById(int id) {
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId() == id) {
                return employees.get(i);
            }
        }
        return null;
    }

    @Override
    public Employee findByUsername(String username) {
        if (username == null) {
            return null;
        }
        String normalized = username.trim().toLowerCase();
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (emp.getUsername() != null && emp.getUsername().toLowerCase().equals(normalized)) {
                return emp;
            }
        }
        return null;
    }

    @Override
    public List<Employee> findByRole(UserRole role) {
        List<Employee> result = new ArrayList<Employee>();
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getRole() == role) {
                result.add(employees.get(i));
            }
        }
        return result;
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        employee.setId(store.nextEmployeeId());
        store.getEmployees().add(employee);
        return employee;
    }

    @Override
    public void updateEmployee(Employee employee) {
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId() == employee.getId()) {
                employees.set(i, employee);
                return;
            }
        }
    }

    @Override
    public void deleteEmployee(int id) {
        List<Employee> employees = store.getEmployees();
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId() == id) {
                employees.remove(i);
                return;
            }
        }
    }
}
