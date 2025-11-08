package pl.bartekk;

import pl.bartekk.exception.ApiException;
import pl.bartekk.model.CompanyStatistics;
import pl.bartekk.model.Employee;
import pl.bartekk.model.ImportSummary;
import pl.bartekk.service.ApiService;
import pl.bartekk.service.EmployeeService;
import pl.bartekk.service.ImportService;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        var employeeService = new EmployeeService();
        var importService = new ImportService(employeeService);
        var apiService = new ApiService();

        String csvPath = args.length > 0 ? args[0] : "employees.csv";

        System.out.println("=== Import z CSV ===");
        ImportSummary summary = importService.importFromCsv(csvPath);
        System.out.println("Zaimportowano: " + summary.importedCount());
        if (!summary.errors().isEmpty()) {
            System.out.println("Błędy importu:");
            summary.errors().forEach(System.out::println);
        }

        System.out.println("\n=== Pobieranie z API ===");
        try {
            List<Employee> apiEmployees = apiService.fetchEmployeesFromApi("https://jsonplaceholder.typicode.com/users");
            employeeService.addAll(apiEmployees);
            System.out.println("Dodano z API: " + apiEmployees.size());
        } catch (ApiException e) {
            System.out.println("Błąd API: " + e.getMessage());
        }

        System.out.println("\n=== Niespójności wynagrodzeń (poniżej stawki bazowej) ===");
        List<Employee> inconsistent = employeeService.validateSalaryConsistency();
        inconsistent.forEach(e -> System.out.println(e.getFullName() + ", stanowisko=" + e.getPosition() + ", pensja=" + e.getSalary() + ", baza=" + e.getPosition().getBaseSalary()));
        if (inconsistent.isEmpty()) {
            System.out.println("Brak niespójności");
        }

        System.out.println("\n=== Statystyki firm ===");
        Map<String, CompanyStatistics> stats = employeeService.getCompanyStatistics();
        stats.forEach((company, stat) -> System.out.println(company + " -> " + stat));
    }
}
