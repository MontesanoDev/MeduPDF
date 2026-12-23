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

package it.leonardomontemurro.medupdf.core;

import it.leonardomontemurro.medupdf.util.FileService;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdfwriter.compress.CompressParameters;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Merge {

    private final List<File> sources;
    private final OutputTarget output;
    private File outputDirectory;
    private final List<File> outputFiles = new ArrayList<>();

    public Merge(List<File> files) {
        this(files, OutputTarget.DEFAULT);
    }

    public Merge(List<File> files, OutputTarget output) {
        this.sources = files;
        this.output = output;
    }

    public void execute() {
        try {
            PDFMergerUtility merger = new PDFMergerUtility();
            for (File pdf : sources) {
                merger.addSource(pdf);
            }

            outputDirectory = output.directoryFor(sources);
            String finalPath = FileService.getUniqueFilePath(outputDirectory.getAbsolutePath(), output.nameOr("merged"));
            merger.setDestinationFileName(finalPath);

            merger.mergeDocuments(IOUtils.createMemoryOnlyStreamCache(), CompressParameters.DEFAULT_COMPRESSION);
            outputFiles.add(new File(finalPath));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public File getOutputDirectory() {
        return outputDirectory;
    }

    public List<File> getOutputFiles() {
        return outputFiles;
    }

}
