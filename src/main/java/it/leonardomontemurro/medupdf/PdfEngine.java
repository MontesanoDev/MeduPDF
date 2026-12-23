/*
 * MeduPDF - A lightweight, native tool for manipulating PDF files.
 * Copyright (C) 2026 Leonardo Montemurro
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package it.leonardomontemurro.medupdf;

import it.leonardomontemurro.medupdf.core.*;
import it.leonardomontemurro.medupdf.util.AlertService;
import it.leonardomontemurro.medupdf.util.FileService;
import it.leonardomontemurro.medupdf.util.I18N;
import javafx.application.Platform;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class PdfEngine {

    private Runnable onOperationStarted;
    private Runnable onOperationAborted;
    private Runnable onPdfInfoCompleted;
    private Consumer<OperationResult> onOperationCompleted;
    private Consumer<List<PdfInfoData>> onPdfInfoReady;

    public void convertToJpeg(List<File> pdfs, int dpi, OutputTarget output) {
        run("alert.convert.jpg.error", () -> {
            PdfToJpeg op = new PdfToJpeg(pdfs, dpi, output);
            op.execute();
            return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), pdfs.size());
        });
    }

    public void protectFile(List<File> pdfs, char[] password, OutputTarget output) {
        if (!new FileService().isValidPassword(password)) {
            AlertService.warning(I18N.get("alert.blank.password"));
            return;
        }
        run("alert.protect.error", () -> {
            try {
                Protect op = new Protect(pdfs, password, output);
                op.execute();
                return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), pdfs.size());
            } finally {
                Arrays.fill(password, '\0');
            }
        });
    }

    public void unprotectFile(List<File> pdfs, char[] password, OutputTarget output) {
        if (!new FileService().isValidPassword(password)) {
            AlertService.warning(I18N.get("alert.blank.password"));
            return;
        }
        run("alert.unprotect.error", "alert.wrong.password", () -> {
            try {
                Unprotect op = new Unprotect(pdfs, password, output);
                if (!op.execute()) {
                    throw new NothingToProcess("alert.not.encrypted.pdf");
                }
                return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), op.getOutputFiles().size());
            } finally {
                Arrays.fill(password, '\0');
            }
        });
    }

    public void editMetadata(List<File> pdfs, String title, String author, String keywords, boolean nuclear,
                             OutputTarget output) {
        if (!nuclear && !checkOperation(title, author, keywords)) {
            AlertService.warning(I18N.get("alert.blank.metadata.input"));
            return;
        }
        run("alert.metadata.error", () -> {
            Metadata op = new Metadata(pdfs, title, author, keywords, nuclear, output);
            op.execute();
            return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), pdfs.size());
        });
    }

    public void mergeFile(List<File> pdfs, OutputTarget output) {
        if (pdfs.size() < 2) {
            AlertService.warning(I18N.get("alert.single.file.merge.error"));
            return;
        }
        run("alert.merge.error", () -> {
            Merge op = new Merge(pdfs, output);
            op.execute();
            return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), pdfs.size());
        });
    }

    public void flattenFile(List<File> pdfs, OutputTarget output) {
        run("alert.flatten.error", () -> {
            Flatten op = new Flatten(pdfs, output);
            if (!op.execute()) {
                throw new NothingToProcess("alert.no.form.pdf");
            }
            return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), op.getOutputFiles().size());
        });
    }

    public void splitFile(List<File> pdfs, List<int[]> ranges, boolean isSplitAllPagesSelected, OutputTarget output) {
        run("alert.split.error", () -> {
            Split op = new Split(pdfs, ranges, isSplitAllPagesSelected, output);
            op.execute();
            if (op.getOutputFiles().isEmpty()) {
                throw new NothingToProcess("alert.split.no.pages");
            }
            return new OperationResult(op.getOutputDirectory(), op.getOutputFiles(), pdfs.size());
        });
    }

    public void pdfInfo(List<File> pdfs) {
        run("alert.pdfinfo.error", () -> {
            List<PdfInfoData> result = new PdfInfo(pdfs).execute();
            Platform.runLater(() -> {
                onPdfInfoReady.accept(result);
                onPdfInfoCompleted.run();
            });
            return null;
        });
    }

    private void run(String errorKey, Callable<OperationResult> operation) {
        run(errorKey, "alert.password.protected.pdf", operation);
    }

    private void run(String errorKey, String passwordErrorKey, Callable<OperationResult> operation) {
        onOperationStarted.run();
        Thread.startVirtualThread(() -> {
            try {
                OperationResult result = operation.call();
                Platform.runLater(() -> onOperationCompleted.accept(result));
            } catch (NothingToProcess e) {
                Platform.runLater(onOperationAborted);
                AlertService.warning(I18N.get(e.warningKey));
            } catch (Exception | OutOfMemoryError e) {
                Platform.runLater(onOperationAborted);
                if (isPasswordError(e)) {
                    AlertService.warning(I18N.get(passwordErrorKey));
                } else {
                    AlertService.error(I18N.get(errorKey) + ": " + e.getMessage());
                }
            }
        });
    }

    private static boolean isPasswordError(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof InvalidPasswordException || cause instanceof ProtectedPdfException) {
                return true;
            }
        }
        return false;
    }

    private boolean checkOperation(String title, String author, String keywords){
        return !title.isBlank() || !author.isBlank() || !keywords.isBlank();
    }

    public void setOnOperationStarted(Runnable callback) {
        this.onOperationStarted = callback;
    }

    public void setOnOperationCompleted(Consumer<OperationResult> callback) {
        this.onOperationCompleted = callback;
    }

    public void setOnOperationAborted(Runnable callback) {
        this.onOperationAborted = callback;
    }

    public void setOnPdfInfoReady(Consumer<List<PdfInfoData>> callback) {
        this.onPdfInfoReady = callback;
    }

    public void setOnPdfInfoCompleted(Runnable onPdfInfoCompleted) {
        this.onPdfInfoCompleted = onPdfInfoCompleted;
    }

    private static final class NothingToProcess extends Exception {
        private final String warningKey;

        private NothingToProcess(String warningKey) {
            this.warningKey = warningKey;
        }
    }
}
