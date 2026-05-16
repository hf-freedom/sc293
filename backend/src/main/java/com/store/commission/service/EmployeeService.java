package com.store.commission.service;

import com.store.commission.model.Employee;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    
    private final InMemoryRepository repository;
    
    public EmployeeService(InMemoryRepository repository) {
        this.repository = repository;
    }
    
    public Employee createEmployee(Employee employee) {
        employee.setStatus("ACTIVE");
        return repository.saveEmployee(employee);
    }
    
    public Employee updateEmployee(Employee employee) {
        return repository.saveEmployee(employee);
    }
    
    public Optional<Employee> getEmployeeById(Long id) {
        return repository.findEmployeeById(id);
    }
    
    public List<Employee> getAllEmployees() {
        return repository.findAllEmployees();
    }
    
    public List<Employee> getActiveEmployees() {
        return repository.findActiveEmployees();
    }
    
    public void deleteEmployee(Long id) {
        repository.deleteEmployee(id);
    }
    
    public Employee resignEmployee(Long id, LocalDate resignDate) {
        Optional<Employee> optEmployee = repository.findEmployeeById(id);
        if (optEmployee.isPresent()) {
            Employee employee = optEmployee.get();
            employee.setResignDate(resignDate);
            employee.setStatus("RESIGNED");
            return repository.saveEmployee(employee);
        }
        return null;
    }
    
    public boolean isEmployeeActive(Long employeeId, LocalDate date) {
        Optional<Employee> optEmployee = repository.findEmployeeById(employeeId);
        if (optEmployee.isEmpty()) {
            return false;
        }
        Employee employee = optEmployee.get();
        if (!"ACTIVE".equals(employee.getStatus())) {
            return false;
        }
        if (employee.getResignDate() != null && !date.isBefore(employee.getResignDate())) {
            return false;
        }
        return true;
    }
}
