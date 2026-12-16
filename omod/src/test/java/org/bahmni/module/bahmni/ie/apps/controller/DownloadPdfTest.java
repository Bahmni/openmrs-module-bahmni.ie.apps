package org.bahmni.module.bahmni.ie.apps.controller;

import org.junit.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class DownloadPdfTest {

    private final Path baseDir = Paths.get("/home/bahmni/pdf/").toAbsolutePath().normalize();

    @Test
    public void shouldResolveAPlainFileNameInsideTheDirectory() {
        assertEquals(baseDir.resolve("form.pdf"), DownloadPdf.resolveInside(baseDir, "form.pdf"));
    }

    @Test
    public void shouldResolveASubdirectoryInsideTheDirectory() {
        assertEquals(baseDir.resolve("a/form.pdf"), DownloadPdf.resolveInside(baseDir, "a/form.pdf"));
    }

    @Test
    public void shouldRejectParentSegments() {
        assertNull(DownloadPdf.resolveInside(baseDir, "../../../etc/hostname"));
        assertNull(DownloadPdf.resolveInside(baseDir, "a/../../b"));
    }

    @Test
    public void shouldRejectAnAbsolutePath() {
        assertNull(DownloadPdf.resolveInside(baseDir, "/etc/hostname"));
    }

    @Test
    public void shouldRejectTheDirectoryItself() {
        assertNull(DownloadPdf.resolveInside(baseDir, ""));
        assertNull(DownloadPdf.resolveInside(baseDir, "."));
        assertNull(DownloadPdf.resolveInside(baseDir, "a/.."));
    }

    @Test
    public void shouldRejectASiblingDirectoryWithTheSamePrefix() {
        assertNull(DownloadPdf.resolveInside(baseDir, "../pdf-other/form.pdf"));
    }

    @Test
    public void shouldRejectANulByte() {
        assertNull(DownloadPdf.resolveInside(baseDir, "form.pdf\u0000.txt"));
    }
}
