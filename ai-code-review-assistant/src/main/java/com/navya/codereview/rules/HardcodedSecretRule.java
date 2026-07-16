package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Flags likely hardcoded credentials: string literals assigned to variables
 * whose names suggest secrets (password, apiKey, token, secret).
 */
public final class HardcodedSecretRule implements ReviewRule {

    private static final Pattern SECRET_PATTERN = Pattern.compile(
            "(?i)(password|passwd|apikey|api_key|secret|token)\\s*=\\s*\"[^\"]+\"");

    @Override
    public String name() {
        return "HardcodedSecretRule";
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
            if (SECRET_PATTERN.matcher(line).find()) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.CRITICAL, name(),
                        "Possible hardcoded credential in source code",
                        "Move secrets to environment variables or a secrets manager"));
            }
        }
        return issues;
    }
}
