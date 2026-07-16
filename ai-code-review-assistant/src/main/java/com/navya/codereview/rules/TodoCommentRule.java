package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Flags leftover TODO / FIXME comments so unfinished work is visible in review.
 */
public final class TodoCommentRule implements ReviewRule {

    @Override
    public String name() {
        return "TodoCommentRule";
    }

    @Override
    public List<Issue> apply(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        List<String> lines = file.lines();

        for (int i = 0; i < lines.size(); i++) {
            String upper = lines.get(i).toUpperCase();
            if (upper.contains("TODO") || upper.contains("FIXME")) {
                issues.add(new Issue(
                        file.fileName(), i + 1, Severity.INFO, name(),
                        "Unresolved TODO/FIXME comment",
                        "Resolve it or track it in the issue tracker before merging"));
            }
        }
        return issues;
    }
}
