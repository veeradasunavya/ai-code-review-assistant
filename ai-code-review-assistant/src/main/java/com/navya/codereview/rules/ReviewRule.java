package com.navya.codereview.rules;

import com.navya.codereview.model.Issue;
import com.navya.codereview.model.SourceFile;

import java.util.List;

/**
 * Strategy interface for a single review rule. Implementations inspect a
 * source file and return zero or more findings.
 */
public interface ReviewRule {

    String name();

    List<Issue> apply(SourceFile file);
}
