package it.leonardomontemurro.medupdf.core;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OutputTargetTest {

    @TempDir
    Path tempDir;

    private File chosen;

    @BeforeEach
    void createChosenFolder() throws IOException {
        chosen = Files.createDirectory(tempDir.resolve("chosen")).toFile();
    }

    @Test
    void testNameIsCleaned() {
        assertEquals("report", new OutputTarget(null, " report.PDF ").name());
        assertEquals("report", new OutputTarget(null, "report. .").name());
        assertEquals("report.v2", new OutputTarget(null, "report.v2").name());
        assertEquals("", new OutputTarget(null, "..").name());
        assertEquals("", new OutputTarget(null, ".pdf").name());
    }

    @Test
    void testDefaultKeepsSourceFolderAndOperationName() throws IOException {
        File source = createPdf("a.pdf", 1);

        assertEquals(tempDir.toFile(), OutputTarget.DEFAULT.directoryFor(List.of(source)));
        assertEquals("merged", OutputTarget.DEFAULT.nameOr("merged"));
    }

    @Test
    void testMergeUsesChosenFolderAndName() throws IOException {
        Merge merge = new Merge(List.of(createPdf("a.pdf", 1), createPdf("b.pdf", 1)), new OutputTarget(chosen, "report"));
        merge.execute();

        assertEquals(chosen, merge.getOutputDirectory());
        assertEquals(List.of(new File(chosen, "report.pdf")), merge.getOutputFiles());
        assertTrue(new File(chosen, "report.pdf").isFile());
    }

    @Test
    void testChosenFolderWithoutNameKeepsOperationName() throws IOException {
        Merge merge = new Merge(List.of(createPdf("a.pdf", 1), createPdf("b.pdf", 1)), new OutputTarget(chosen, ""));
        merge.execute();

        assertEquals(List.of(new File(chosen, "merged.pdf")), merge.getOutputFiles());
    }

    @Test
    void testChosenNameNeverOverwritesExistingFile() throws IOException {
        File source = createPdf("a.pdf", 1);
        long size = source.length();

        Merge merge = new Merge(List.of(source, createPdf("b.pdf", 1)), new OutputTarget(null, "a"));
        merge.execute();

        assertEquals(List.of(tempDir.resolve("a (1).pdf").toFile()), merge.getOutputFiles());
        assertEquals(size, source.length());
    }

    @Test
    void testSplitNumbersEveryOutput() throws IOException {
        File source = createPdf("a.pdf", 3);

        Split pages = new Split(List.of(source), null, true, new OutputTarget(chosen, "page"));
        pages.execute();
        Split range = new Split(List.of(source), List.of(new int[]{1, 2}), false, new OutputTarget(chosen, "range"));
        range.execute();

        assertEquals(List.of(new File(chosen, "page.pdf"), new File(chosen, "page (1).pdf"), new File(chosen, "page (2).pdf")),
                pages.getOutputFiles());
        assertEquals(List.of(new File(chosen, "range.pdf")), range.getOutputFiles());
    }

    @Test
    void testProtectAndUnprotectUseChosenFolderAndName() throws IOException {
        Protect protect = new Protect(List.of(createPdf("a.pdf", 1)), "pw".toCharArray(), new OutputTarget(chosen, "locked"));
        protect.execute();
        Unprotect unprotect = new Unprotect(protect.getOutputFiles(), "pw".toCharArray(), new OutputTarget(tempDir.toFile(), "open"));

        assertTrue(unprotect.execute());
        assertEquals(List.of(new File(chosen, "locked.pdf")), protect.getOutputFiles());
        assertEquals(List.of(tempDir.resolve("open.pdf").toFile()), unprotect.getOutputFiles());
    }

    @Test
    void testMetadataUsesChosenFolderAndName() throws IOException {
        Metadata metadata = new Metadata(List.of(createPdf("a.pdf", 1)), "Title", "", "", false, new OutputTarget(chosen, "report"));
        metadata.execute();

        assertEquals(List.of(new File(chosen, "report.pdf")), metadata.getOutputFiles());
    }

    @Test
    void testJpegFoldersUseChosenFolderAndName() throws IOException {
        List<File> sources = List.of(createPdf("a.pdf", 1), createPdf("b.pdf", 1));

        PdfToJpeg named = new PdfToJpeg(sources, 72, new OutputTarget(chosen, "photos"));
        named.execute();
        PdfToJpeg unnamed = new PdfToJpeg(sources, 72, new OutputTarget(chosen, ""));
        unnamed.execute();

        assertEquals(List.of(new File(chosen, "photos"), new File(chosen, "photos(1)")), named.getOutputFiles());
        assertEquals(List.of(new File(chosen, "a_images"), new File(chosen, "b_images")), unnamed.getOutputFiles());
        assertTrue(new File(chosen, "photos/page_1.jpg").isFile());
    }

    private File createPdf(String name, int pages) throws IOException {
        File file = tempDir.resolve(name).toFile();
        try (PDDocument document = new PDDocument()) {
            for (int i = 0; i < pages; i++) {
                document.addPage(new PDPage());
            }
            document.save(file);
        }
        return file;
    }
}
