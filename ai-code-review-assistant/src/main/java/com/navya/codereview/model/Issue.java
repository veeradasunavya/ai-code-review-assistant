package com.navya.codereview.model;

import java.util.Objects;

/**
 * An immutable review finding: what was found, where, how severe it is,
 * and what the reviewer recommends.
 */
public final class Issue {

    private final String fileName;
    private final int lineNumber;
    private final Severity severity;
    private final String ruleName;
    private final String message;
    private final String recommendation;

    public Issue(String fileName, int lineNumber, Severity severity,
                 String ruleName, String message, String recommendation) {
        this.fileName = Objects.requireNonNull(fileName);
        this.lineNumber = lineNumber;
        this.severity = Objects.requireNonNull(severity);
        this.ruleName = Objects.requireNonNull(ruleName);
        this.message = Objects.requireNonNull(message);
        this.recommendation = Objects.requireNonNull(recommendation);
    }

    public String fileName() { return fileName; }
    public int lineNumber() { return lineNumber; }
    public Severity severity() { return severity; }
    public String ruleName() { return ruleName; }
    public String message() { return message; }
    public String recommendation() { return recommendation; }

    @Override
    public String toString() {
        return String.format("[%s] %s:%d %s - %s",
                severity, fileName, lineNumber, ruleName, message);
    }
}
