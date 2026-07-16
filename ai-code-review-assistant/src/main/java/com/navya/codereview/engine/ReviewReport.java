package com.navya.codereview.engine;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregated result of a review run, with a weighted quality score:
 * 100 minus severity penalties, floored at 0.
 */
public final class ReviewReport {

    private final int filesReviewed;
    private final List<Issue> issues;

    public ReviewReport(int filesReviewed, List<Issue> issues) {
        this.filesReviewed = filesReviewed;
        this.issues = List.copyOf(issues);
    }

    public int filesReviewed() {
        return filesReviewed;
    }

    public List<Issue> issues() {
        return issues;
    }

    public int totalIssues() {
        return issues.size();
    }

    public long countBySeverity(Severity severity) {
        return issues.stream().filter(i -> i.severity() == severity).count();
    }

    public Map<String, List<Issue>> issuesByFile() {
        return issues.stream().collect(Collectors.groupingBy(Issue::fileName));
    }

    public int qualityScore() {
        int penalty = issues.stream().mapToInt(i -> i.severity().penalty()).sum();
        return Math.max(0, 100 - penalty);
    }
}
