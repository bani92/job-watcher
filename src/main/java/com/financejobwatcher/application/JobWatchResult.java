package com.financejobwatcher.application;

import java.util.List;

public record JobWatchResult(int notifiedCount, List<String> warnings, List<String> errors) {
    public JobWatchResult {
        warnings = List.copyOf(warnings);
        errors = List.copyOf(errors);
    }

    public boolean isSuccessful() {
        return errors.isEmpty();
    }
}

