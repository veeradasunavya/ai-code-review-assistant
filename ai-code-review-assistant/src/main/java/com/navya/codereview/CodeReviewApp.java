package com.navya.codereview;

import com.navya.codereview.engine.CodeReviewEngine;
import com.navya.codereview.engine.ReviewReport;
import com.navya.codereview.report.MarkdownReportWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point. Reviews a single Java file or every Java file under a directory,
 * prints a summary, and writes a Markdown report to reports/review-report.md.
 */
public final class CodeReviewApp {

    private CodeReviewApp() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Usage: java -jar ai-code-review-assistant.jar <file-or-directory>");
            System.exit(1);
        }

        Path target = Paths.get(args[0]);
        if (!Files.exists(target)) {
            System.err.println("Path not found: " + target.toAbsolutePath());
            System.exit(1);
        }

        CodeReviewEngine engine = CodeReviewEngine.withDefaultRules();
        ReviewReport report = engine.review(target);

        Path reportPath = Paths.get("reports", "review-report.md");
        new MarkdownReportWriter().write(report, reportPath);

        System.out.println();
        System.out.println("==== Code Review Summary ====");
        System.out.println("Files reviewed : " + report.filesReviewed());
        System.out.printf("Issues found   : %d  (CRITICAL: %d, MAJOR: %d, MINOR: %d, INFO: %d)%n",
                report.totalIssues(),
                report.countBySeverity(com.navya.codereview.model.Severity.CRITICAL),
                report.countBySeverity(com.navya.codereview.model.Severity.MAJOR),
                report.countBySeverity(com.navya.codereview.model.Severity.MINOR),
                report.countBySeverity(com.navya.codereview.model.Severity.INFO));
        System.out.println("Quality score  : " + report.qualityScore() + "/100");
        System.out.println("Report         : " + reportPath);
    }
}
