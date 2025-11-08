# Przemysłowe Zadanie 2 — Integracja CSV i REST API

## Wymagania
- Java 17+
- Maven 3.8+

## Budowanie i uruchomienie

1. Zbuduj projekt:
   ```bash
   mvn -q -e -DskipTests package
   ```

2. Uruchom aplikację (domyślnie użyje pliku `employees.csv` w katalogu głównym projektu):
   ```bash
   mvn -q exec:java
   ```

3. Opcjonalnie podaj własną ścieżkę do CSV:
   ```bash
   mvn -q exec:java -Dexec.args="/pełna/ścieżka/do/plik.csv"
   ```

## Struktura danych CSV
Nagłówek + kolumny:
```
firstName,lastName,email,company,position,salary
```
- Pusta linia jest pomijana.
- Walidacja:
  - `position` musi być jedną z wartości w enum `Position` (np. PROGRAMISTA, MANAGER, HR, ANALITYK, TESTER, DEVOPS)
  - `salary` > 0
- Błędne wiersze nie przerywają importu — trafiają do `ImportSummary.errors` wraz z numerem linii i opisem.

## Opis działania
- Import z CSV: `ImportService#importFromCsv(String path)`
- Integracja z API: `ApiService#fetchEmployeesFromApi(String url)` (używa HttpClient + Gson). Użytkownicy z API dostają stanowisko `PROGRAMISTA` i jego bazową stawkę.
- Operacje analityczne w `EmployeeService`:
  - `validateSalaryConsistency()` — lista osób z pensją poniżej stawki bazowej stanowiska
  - `getCompanyStatistics()` — mapa: firma -> `CompanyStatistics` (liczba pracowników, średnie wynagrodzenie, osoba z najwyższą pensją)

## Przykładowy plik
W repozytorium znajduje się `employees.csv` z poprawnymi i błędnymi wierszami do demonstracji.

## Uwaga o kodowaniu i separatorach
- Plik CSV powinien być w UTF-8.
- Separator to przecinek `,`.

## Licencje i zależności
- JSON: Gson 2.10.1 (Maven)
