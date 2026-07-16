package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Flags overly broad exception handling: catching {@code Exception} or
 * {@code Throwable} hides specific failure modes and can mask bugs.
 */
public final class BroadExceptionRule implements ReviewRule {

    private static final Pattern BROAD_CATCH = Pattern.compile(
            "catch\\s*\\(\\s*(Exception|Throwable)\\s+\\w+\\s*\\)");

    @Override
    public String name() {
        return "BroadExceptionRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            if (BROAD_CATCH.matcher(lines.get(i)).find()) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.MAJOR, name(),
                        "Catching a broad exception type (Exception/Throwable)",
                        "Catch the most specific exception types the code can actually throw"));
            }
        }
        return issues;
    }
}
