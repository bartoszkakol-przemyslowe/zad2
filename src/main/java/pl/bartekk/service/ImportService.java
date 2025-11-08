package pl.bartekk.service;

import pl.bartekk.model.Employee;
import pl.bartekk.model.ImportSummary;
import pl.bartekk.model.Position;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ImportService {

    private final EmployeeService employeeService;

    public ImportService(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public ImportSummary importFromCsv(String path) {
        List<String> errors = new ArrayList<>();
        int imported = 0;
        int lineNo = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (lineNo == 1) {
                    // skip header
                    continue;
                }
                if (line.trim().isEmpty()) {
                    continue; // skip empty
                }
                String[] parts = line.split(",");
                if (parts.length < 6) {
                    errors.add("Linia " + lineNo + ": Nieprawidłowa liczba kolumn (oczekiwano 6)");
                    continue;
                }
                try {
                    String firstName = parts[0].trim();
                    String lastName = parts[1].trim();
                    String email = parts[2].trim();
                    String company = parts[3].trim();
                    String positionStr = parts[4].trim();
                    String salaryStr = parts[5].trim();

                    Position position = Position.fromString(positionStr);

                    double salary = Double.parseDouble(salaryStr);
                    if (salary <= 0) {
                        throw new IllegalArgumentException("Wynagrodzenie musi być dodatnie");
                    }

                    Employee employee = new Employee(firstName, lastName, email, company, position, salary);
                    employeeService.addEmployee(employee);
                    imported++;
                } catch (IllegalArgumentException e) {
                    errors.add("Linia " + lineNo + ": " + e.getMessage());
                } catch (Exception e) {
                    errors.add("Linia " + lineNo + ": Błąd parsowania - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errors.add("Błąd odczytu pliku: " + e.getMessage());
        }
        return new ImportSummary(imported, errors);
    }
}
