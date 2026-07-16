package com.navya.codereview.report;

import com.navya.codereview.engine.ReviewReport;
import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Writes the review report as a Markdown document, grouped by file and
 * sorted by severity then line number.
 */
public final class MarkdownReportWriter {

    public void write(ReviewReport report, Path outputPath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Code Review Report\n\n");
        sb.append("Generated: ")
          .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
          .append("\n\n");
        sb.append("**Files reviewed:** ").append(report.filesReviewed()).append("  \n");
        sb.append("**Total issues:** ").append(report.totalIssues()).append("  \n");
        sb.append("**Quality score:** ").append(report.qualityScore()).append("/100\n\n");

        sb.append("| Severity | Count |\n|----------|-------|\n");
        for (Severity severity : Severity.values()) {
            sb.append("| ").append(severity).append(" | ")
              .append(report.countBySeverity(severity)).append(" |\n");
        }
        sb.append("\n---\n");

        Map<String, List<Issue>> byFile = report.issuesByFile();
        for (Map.Entry<String, List<Issue>> entry : byFile.entrySet()) {
            sb.append("\n### ").append(entry.getKey()).append("\n\n");
            sb.append("| Line | Severity | Rule | Finding | Recommendation |\n");
            sb.append("|------|----------|------|---------|----------------|\n");

            entry.getValue().stream()
                    .sorted(Comparator.comparing(Issue::severity)
                            .thenComparingInt(Issue::lineNumber))
                    .forEach(issue -> sb.append("| ").append(issue.lineNumber())
                            .append(" | ").append(issue.severity())
                            .append(" | ").append(issue.ruleName())
                            .append(" | ").append(issue.message())
                            .append(" | ").append(issue.recommendation())
                            .append(" |\n"));
        }

        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, sb.toString());
    }
}
