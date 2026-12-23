package it.leonardomontemurro.medupdf.core;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** PDFs that open without a password but are locked by their owner. */
class ProtectedPdfTest {

    @TempDir
    Path tempDir;

    private File locked;

    @BeforeEach
    void createLockedPdf() throws IOException {
        locked = tempDir.resolve("locked.pdf").toFile();
        try (PDDocument document = new PDDocument()) {
            document.addPage(new PDPage());
            PDAcroForm form = new PDAcroForm(document);
            document.getDocumentCatalog().setAcroForm(form);
            PDTextField field = new PDTextField(form);
            field.setPartialName("name");
            form.getFields().add(field);

            StandardProtectionPolicy policy = new StandardProtectionPolicy("owner", "", new AccessPermission());
            policy.setEncryptionKeyLength(256);
            document.protect(policy);
            document.save(locked);
        }
    }

    @Test
    void testMetadataRefusesLockedPdf() {
        Metadata metadata = new Metadata(List.of(locked), "Title", "", "", false);

        assertTrue(hasProtectedCause(assertThrows(RuntimeException.class, metadata::execute)));
        assertFalse(tempDir.resolve("metadata.pdf").toFile().exists());
    }

    @Test
    void testFlattenRefusesLockedPdf() {
        Flatten flatten = new Flatten(List.of(locked));

        assertTrue(hasProtectedCause(assertThrows(RuntimeException.class, flatten::execute)));
        assertFalse(tempDir.resolve("flattened.pdf").toFile().exists());
    }

    @Test
    void testUnprotectAcceptsTheOwnerPassword() throws IOException {
        assertTrue(new Unprotect(List.of(locked), "owner".toCharArray()).execute());

        try (PDDocument document = Loader.loadPDF(tempDir.resolve("unlocked.pdf").toFile())) {
            assertFalse(document.isEncrypted());
        }
    }

    private boolean hasProtectedCause(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ProtectedPdfException) {
                return true;
            }
        }
        return false;
    }
}
