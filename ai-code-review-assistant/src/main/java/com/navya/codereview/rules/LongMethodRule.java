package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flags methods longer than a threshold (default 40 lines). Long methods
 * usually mix responsibilities and are harder to test and review.
 * Uses brace-depth tracking to find method boundaries.
 */
public final class LongMethodRule implements ReviewRule {

    private static final Pattern METHOD_SIGNATURE = Pattern.compile(
            "(public|protected|private)\\s+[\\w<>\\[\\],\\s]+\\s+(\\w+)\\s*\\([^)]*\\)\\s*(throws[^{]+)?\\{");

    private final int maxLines;

    public LongMethodRule() {
        this(40);
    }

    public LongMethodRule(int maxLines) {
        this.maxLines = maxLines;
    }

    @Override
    public String name() {
        return "LongMethodRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            Matcher matcher = METHOD_SIGNATURE.matcher(lines.get(i));
            if (!matcher.find()) {
                continue;
            }
            String methodName = matcher.group(2);
            int endLine = findMethodEnd(lines, i);
            int length = endLine - i + 1;

            if (length > maxLines) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.MAJOR, name(),
                        String.format("Method '%s' is %d lines long (max %d)",
                                methodName, length, maxLines),
                        "Extract smaller, single-purpose methods"));
            }
            i = endLine;
        }
        return issues;
    }

    private int findMethodEnd(List<String> lines, int startLine) {
        int depth = 0;
        for (int i = startLine; i < lines.size(); i++) {
            for (char c : lines.get(i).toCharArray()) {
                if (c == '{') depth++;
                if (c == '}') depth--;
            }
            if (depth == 0 && i > startLine) {
                return i;
            }
        }
        return lines.size() - 1;
    }
}
