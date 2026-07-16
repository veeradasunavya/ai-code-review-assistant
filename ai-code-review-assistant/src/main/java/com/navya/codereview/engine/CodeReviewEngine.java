package com.navya.codereview.engine;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.SourceFile;
import com.navya.codereview.rules.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Runs every configured rule over one file or every .java file under a directory.
 */
public final class CodeReviewEngine {

    private final List<ReviewRule> rules;

    public CodeReviewEngine(List<ReviewRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static CodeReviewEngine withDefaultRules() {
        return new CodeReviewEngine(List.of(
                new EmptyCatchBlockRule(),
                new HardcodedSecretRule(),
                new BroadExceptionRule(),
                new LongMethodRule(),
                new SystemOutRule(),
                new MagicNumberRule(),
                new TodoCommentRule()));
    }

    public ReviewReport review(Path target) throws IOException {
        List<Path> javaFiles = collectJavaFiles(target);
        List<Issue> allIssues = new ArrayList<>();

        for (Path javaFile : javaFiles) {
            SourceFile sourceFile = SourceFile.fromPath(javaFile);
            allIssues.addAll(reviewFile(sourceFile));
        }
        return new ReviewReport(javaFiles.size(), allIssues);
    }

    public List<Issue> reviewFile(SourceFile file) {
        List<Issue> issues = new ArrayList<>();
        for (ReviewRule rule : rules) {
            issues.addAll(rule.apply(file));
        }
        return issues;
    }

    private List<Path> collectJavaFiles(Path target) throws IOException {
        if (Files.isRegularFile(target)) {
            return List.of(target);
        }
        try (Stream<Path> walk = Files.walk(target)) {
            return walk.filter(p -> p.toString().endsWith(".java"))
                       .sorted()
                       .toList();
        }
    }
}
