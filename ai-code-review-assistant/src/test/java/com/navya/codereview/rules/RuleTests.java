package com.navya.codereview.rules;

import com.navya.codereview.engine.CodeReviewEngine;
import com.navya.codereview.engine.ReviewReport;
import com.navya.codereview.model.Issue;
import com.navya.codereview.model.Severity;
import com.navya.codereview.model.SourceFile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuleTests {

    private SourceFile file(String... lines) {
        return new SourceFile("Test.java", List.of(lines));
    }

    @Test
    void emptyCatchBlock_isFlaggedCritical() {
        SourceFile source = file(
                "try {",
                "    doWork();",
                "} catch (Exception e) {}");

        List<Issue> issues = new EmptyCatchBlockRule().apply(source);

        assertEquals(1, issues.size());
        assertEquals(Severity.CRITICAL, issues.get(0).severity());
    }

    @Test
    void nonEmptyCatchBlock_isNotFlagged() {
        SourceFile source = file(
                "try {",
                "    doWork();",
                "} catch (IOException e) { log.error(\"failed\", e); }");

        assertTrue(new EmptyCatchBlockRule().apply(source).isEmpty());
    }

    @Test
    void hardcodedPassword_isFlagged() {
        SourceFile source = file("String password = \"superSecret123\";");

        List<Issue> issues = new HardcodedSecretRule().apply(source);

        assertEquals(1, issues.size());
        assertEquals(Severity.CRITICAL, issues.get(0).severity());
    }

    @Test
    void broadException_isFlagged() {
        SourceFile source = file("} catch (Exception e) { log.error(\"x\", e); }");

        List<Issue> issues = new BroadExceptionRule().apply(source);

        assertEquals(1, issues.size());
        assertEquals(Severity.MAJOR, issues.get(0).severity());
    }

    @Test
    void systemOut_isFlaggedMinor() {
        SourceFile source = file("System.out.println(\"debug\");");

        List<Issue> issues = new SystemOutRule().apply(source);

        assertEquals(1, issues.size());
        assertEquals(Severity.MINOR, issues.get(0).severity());
    }

    @Test
    void todoComment_isFlaggedInfo() {
        SourceFile source = file("// TODO: fix this later");

        List<Issue> issues = new TodoCommentRule().apply(source);

        assertEquals(1, issues.size());
        assertEquals(Severity.INFO, issues.get(0).severity());
    }

    @Test
    void longMethod_isFlagged() {
        String[] lines = new String[46];
        lines[0] = "public void bigMethod() {";
        for (int i = 1; i < 45; i++) {
            lines[i] = "    doStep" + i + "();";
        }
        lines[45] = "}";

        List<Issue> issues = new LongMethodRule(40).apply(file(lines));

        assertEquals(1, issues.size());
        assertTrue(issues.get(0).message().contains("bigMethod"));
    }

    @Test
    void engine_aggregatesIssuesAndScoresQuality() {
        CodeReviewEngine engine = CodeReviewEngine.withDefaultRules();
        SourceFile source = file(
                "String apiKey = \"abc123token\";",
                "System.out.println(\"hi\");",
                "// TODO cleanup");

        List<Issue> issues = engine.reviewFile(source);
        ReviewReport report = new ReviewReport(1, issues);

        assertTrue(report.totalIssues() >= 3);
        assertTrue(report.qualityScore() < 100);
        assertEquals(1, report.filesReviewed());
    }
}
