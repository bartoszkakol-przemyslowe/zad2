package pl.bartekk.service;

import pl.bartekk.model.CompanyStatistics;
import pl.bartekk.model.Employee;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class EmployeeService {
    private final List<Employee> employees = new ArrayList<>();

    public void addEmployee(Employee employee) {
        if (employee != null) {
            employees.add(employee);
        }
    }

    public void addAll(Collection<Employee> employees) {
        if (employees != null) {
            employees.forEach(this::addEmployee);
        }
    }

    public List<Employee> getAll() {
        return Collections.unmodifiableList(employees);
    }

    public List<Employee> validateSalaryConsistency() {
        return employees.stream()
                .filter(e -> e.getSalary() < e.getPosition().getBaseSalary())
                .collect(Collectors.toList());
    }

    public Map<String, CompanyStatistics> getCompanyStatistics() {
        return employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getCompany,
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            long count = list.size();
                            double avg = list.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
                            String top = list.stream()
                                    .max(Comparator.comparingDouble(Employee::getSalary))
                                    .map(Employee::getFullName)
                                    .orElse("");
                            return new CompanyStatistics(count, avg, top);
                        })
                ));
    }
}
