package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Flags System.out / System.err usage in production code. Console output
 * bypasses log levels, formatting, and centralized log collection.
 */
public final class SystemOutRule implements ReviewRule {

    @Override
    public String name() {
        return "SystemOutRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("//") || line.startsWith("*")) {
                continue;
            }
            if (line.contains("System.out.print") || line.contains("System.err.print")) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.MINOR, name(),
                        "Console output used instead of a logger",
                        "Use a logging framework (SLF4J/Logback) with an appropriate level"));
            }
        }
        return issues;
    }
}
