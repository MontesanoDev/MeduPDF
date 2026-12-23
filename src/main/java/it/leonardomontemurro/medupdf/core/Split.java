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
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Split {

    private final List<File> sources;
    private final List<int[]> ranges;
    private final boolean isSplitAllPagesSelected;
    private final OutputTarget output;
    private File outputDirectory;
    private final List<File> outputFiles = new ArrayList<>();

    public Split(List<File> files, List<int[]> ranges, boolean isSplitAllChecked) {
        this(files, ranges, isSplitAllChecked, OutputTarget.DEFAULT);
    }

    public Split(List<File> files, List<int[]> ranges, boolean isSplitAllChecked, OutputTarget output) {
        this.sources = files;
        this.ranges = ranges;
        this.isSplitAllPagesSelected = isSplitAllChecked;
        this.output = output;
    }

    public void execute() {

        outputDirectory = output.directoryFor(sources);
        String outputDirectoryPath = outputDirectory.getAbsolutePath();
        String outputName = output.nameOr("split");

        for (File source : sources) {

            try (PDDocument pdDocument = Loader.loadPDF(source)) {

                if(isSplitAllPagesSelected){
                    Splitter splitter = new Splitter();

                    List<PDDocument> pages = splitter.split(pdDocument);

                    Iterator<PDDocument> iterator = pages.listIterator();

                    while(iterator.hasNext()) {
                        try(PDDocument pd = iterator.next()) {
                            String path = FileService.getUniqueFilePath(outputDirectoryPath, outputName);
                            pd.save(path);
                            outputFiles.add(new File(path));
                        }
                    }
                } else {

                    for (int[] range : ranges) {

                        int from = range[0];
                        int to = range[1];
                        int fileBound = pdDocument.getNumberOfPages();

                        if (from > fileBound && to > fileBound) {
                            continue;
                        }
                        if(to > fileBound){
                            to = fileBound;
                        }
                        if(from > fileBound){
                            from = fileBound;
                        }

                        try (PDDocument document = new PDDocument()) {

                            if (from <= to) {
                                for (int i = from; i <= to; i++) {
                                    document.importPage(pdDocument.getPage(i - 1));
                                }

                            } else {
                                for (int i = from; i >= to; i--) {
                                    document.importPage(pdDocument.getPage(i - 1));
                                }
                            }
                            String path = FileService.getUniqueFilePath(outputDirectoryPath, outputName);
                            document.save(path);
                            outputFiles.add(new File(path));
                        }
                    }
                }

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public File getOutputDirectory() {
        return outputDirectory;
    }

    public List<File> getOutputFiles() {
        return outputFiles;
    }

}
