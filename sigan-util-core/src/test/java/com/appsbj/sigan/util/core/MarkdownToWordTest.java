package com.appsbj.sigan.util.core;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownToWordTest {

    @TempDir
    Path tempDir;

    @Test
    void convertsHeadingsListsAndBoldText() throws Exception {
        Path input = tempDir.resolve("note.md");
        Path output = tempDir.resolve("note.docx");
        Files.writeString(input, "### Title\n- item\nplain **bold** text\n", StandardCharsets.UTF_8);

        MarkdownToWord.convert(input.toString(), output.toString());

        assertTrue(Files.size(output) > 0);
        try (XWPFDocument document = new XWPFDocument(Files.newInputStream(output))) {
            String text = document.getParagraphs().stream()
                    .map(p -> p.getText())
                    .reduce("", (a, b) -> a + b);
            assertTrue(text.contains("Title"));
            assertTrue(text.contains("item"));
            assertTrue(text.contains("bold"));
        }
    }

    @Test
    void missingInputFileFails() {
        assertThrows(Exception.class, () ->
                MarkdownToWord.convert(tempDir.resolve("missing.md").toString(), tempDir.resolve("out.docx").toString()));
        assertFalse(Files.exists(tempDir.resolve("out.docx")));
    }
}
