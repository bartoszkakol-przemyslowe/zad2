package pl.bartekk.service;

import com.google.gson.*;
import pl.bartekk.exception.ApiException;
import pl.bartekk.model.Employee;
import pl.bartekk.model.Position;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ApiService {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<Employee> fetchEmployeesFromApi(String url) throws ApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                throw new ApiException("Błąd HTTP: status=" + status);
            }
            String body = response.body();
            return parseEmployees(body);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Błąd komunikacji z API", e);
        } catch (JsonParseException e) {
            throw new ApiException("Błąd parsowania JSON", e);
        }
    }

    private List<Employee> parseEmployees(String json) {
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        List<Employee> result = new ArrayList<>();
        for (JsonElement el : arr) {
            JsonObject obj = el.getAsJsonObject();
            String fullName = obj.get("name").getAsString();
            String[] parts = fullName.trim().split(" ", 2);
            String firstName = parts.length > 0 ? parts[0] : "";
            String lastName = parts.length > 1 ? parts[1] : "";
            String email = obj.get("email").getAsString();
            String company = obj.getAsJsonObject("company").get("name").getAsString();

            Position position = Position.PROGRAMISTA;
            double salary = position.getBaseSalary();
            result.add(new Employee(firstName, lastName, email, company, position, salary));
        }
        return result;
    }
}
