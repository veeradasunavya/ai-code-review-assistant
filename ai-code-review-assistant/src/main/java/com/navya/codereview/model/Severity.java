package com.navya.codereview.model;

/**
 * Severity levels for review findings, ordered from most to least severe.
 * Each severity carries a penalty weight used in the quality score.
 */
public enum Severity {

    CRITICAL(15),
    MAJOR(7),
    MINOR(3),
    INFO(1);

    private final int penalty;

    Severity(int penalty) {
        this.penalty = penalty;
    }

    public int penalty() {
        return penalty;
    }
}
