package pl.bartekk.model;

public enum Position {
    PROGRAMISTA(7000.0),
    MANAGER(10000.0),
    HR(6000.0),
    ANALITYK(8000.0),
    TESTER(6500.0),
    DEVOPS(9000.0);

    private final double baseSalary;

    Position(double baseSalary) {
        this.baseSalary = baseSalary;
        }

    public double getBaseSalary() {
        return baseSalary;
    }

    public static Position fromString(String name) {
        if (name == null) throw new IllegalArgumentException("Position is null");
        return Position.valueOf(name.trim().toUpperCase());
    }
}
