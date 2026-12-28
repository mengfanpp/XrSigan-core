package com.appsbj.sigan.util.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileUtilTest {

    @Test
    void resolvesCommonContentTypes() {
        assertEquals("application/pdf", FileUtil.getContentTypeByExtension("PDF"));
        assertEquals("image/jpeg", FileUtil.getContentTypeByExtension("jpg"));
        assertEquals("application/octet-stream", FileUtil.getContentTypeByExtension("unknown"));
        assertEquals("application/octet-stream", FileUtil.getContentTypeByExtension(" "));
    }

    @Test
    void extractsFileNameParts() {
        assertEquals("pdf", FileUtil.getFileExtension("report.PDF".replace("PDF", "pdf")));
        assertEquals("pdf", FileUtil.getFileExtension("report.pdf"));
        assertEquals("", FileUtil.getFileExtension("README"));
        assertEquals("report", FileUtil.getFileNameWithoutExtension("report.pdf"));
        assertEquals("archive.tar", FileUtil.getFileNameWithoutExtension("archive.tar.gz"));
    }

    @Test
    void encodesDownloadNamesAndFormatsSizes() {
        assertEquals("a%20b.txt", FileUtil.encodeFileName("a b.txt"));
        assertEquals("0 B", FileUtil.formatFileSize(-1));
        assertEquals("512 B", FileUtil.formatFileSize(512));
        assertEquals("1.00 KB", FileUtil.formatFileSize(1024));
        assertEquals("1.00 MB", FileUtil.formatFileSize(1024 * 1024));
    }
}
