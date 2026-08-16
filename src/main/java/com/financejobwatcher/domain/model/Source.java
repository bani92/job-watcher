package com.financejobwatcher.domain.model;

public enum Source {
    SARAMIN("사람인"),
    JOBKOREA("잡코리아");

    private final String displayName;

    Source(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
