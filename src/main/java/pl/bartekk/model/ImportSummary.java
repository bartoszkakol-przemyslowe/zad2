package pl.bartekk.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record ImportSummary(int importedCount, List<String> errors) {
    public ImportSummary(int importedCount, List<String> errors) {
        this.importedCount = importedCount;
        this.errors = new ArrayList<>(errors);
    }

    @Override
    public List<String> errors() {
        return Collections.unmodifiableList(errors);
    }

    @Override
    public String toString() {
        return "ImportSummary{" +
                "importedCount=" + importedCount +
                ", errors=" + errors +
                '}';
    }
}
