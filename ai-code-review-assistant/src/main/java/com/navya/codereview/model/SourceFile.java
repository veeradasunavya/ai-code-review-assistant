package com.navya.codereview.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/**
 * A parsed source file: its name and its lines, read once and shared by all rules.
 */
public final class SourceFile {

    private final String fileName;
    private final List<String> lines;

    public SourceFile(String fileName, List<String> lines) {
        this.fileName = fileName;
        this.lines = List.copyOf(lines);
    }

    public static SourceFile fromPath(Path path) throws IOException {
        return new SourceFile(path.getFileName().toString(), Files.readAllLines(path));
    }

    public String fileName() {
        return fileName;
    }

    public List<String> lines() {
        return Collections.unmodifiableList(lines);
    }
}
