package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Flags catch blocks that silently swallow exceptions, e.g. {@code catch (Exception e) {}}.
 * Swallowed exceptions hide failures and make production issues very hard to debug.
 */
public final class EmptyCatchBlockRule implements ReviewRule {

    private static final Pattern CATCH_PATTERN = Pattern.compile("catch\\s*\\(.*\\)\\s*\\{");

    @Override
    public String name() {
        return "EmptyCatchBlockRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!CATCH_PATTERN.matcher(line).find()) {
                continue;
            }

            String afterBrace = line.substring(line.indexOf('{') + 1).trim();
            boolean emptyInline = afterBrace.equals("}");
            boolean emptyNextLine = afterBrace.isEmpty()
                    && i + 1 < lines.size()
                    && lines.get(i + 1).trim().equals("}");

            if (emptyInline || emptyNextLine) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.CRITICAL, name(),
                        "Empty catch block swallows the exception",
                        "Log the exception with context or rethrow it as a domain exception"));
            }
        }
        return issues;
    }
}
