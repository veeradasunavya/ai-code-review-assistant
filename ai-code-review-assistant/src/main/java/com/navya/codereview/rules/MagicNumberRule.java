package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flags unexplained numeric literals in logic (comparisons, arithmetic).
 * Skips 0, 1, -1 and constant declarations, which are conventionally fine.
 */
public final class MagicNumberRule implements ReviewRule {

    private static final Pattern NUMBER_IN_LOGIC = Pattern.compile(
            "(==|!=|<=|>=|<|>|\\+|-|\\*|/|%)\\s*(\\d{2,})");

    private static final Set<String> ALLOWED = Set.of("10", "100", "1000");

    @Override
    public String name() {
        return "MagicNumberRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("//") || line.startsWith("*")
                    || line.contains("final ") || line.contains("static ")) {
                continue;
            }
            Matcher matcher = NUMBER_IN_LOGIC.matcher(line);
            while (matcher.find()) {
                String number = matcher.group(2);
                if (!ALLOWED.contains(number)) {
                    issues.add(new Issue(
                            file.fileName(), i + 1, Severity.MINOR, name(),
                            "Magic number '" + number + "' used in logic",
                            "Extract it into a well-named constant"));
                }
            }
        }
        return issues;
    }
}
