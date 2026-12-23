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

package it.leonardomontemurro.medupdf.ui;

import it.leonardomontemurro.medupdf.core.OperationResult;
import it.leonardomontemurro.medupdf.core.PdfInfoData;
import it.leonardomontemurro.medupdf.util.FileService;
import it.leonardomontemurro.medupdf.util.I18N;
import javafx.beans.binding.BooleanBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.List;

public class ResultView {

    private final VBox sceneContainer = new VBox(30);
    private final VBox resultBox = new VBox(24);
    private final ScrollPane scrollPane = new ScrollPane();
    private final FlowPane flowPane = new FlowPane();
    private final Label fileName = new Label();
    private final Label fileType = new Label();
    private final Label processedDocuments = new Label();
    private final Label resultTitle = new Label();
    private final Button openDocument = new Button();
    private final Button openFolder = new Button();
    private final Button backToHome = new Button();
    private final ProgressIndicator progressIndicator = new ProgressIndicator();
    private Runnable onHomeSelected;
    private File outputDirectory;
    private File outputDocument;

    public ResultView() {
        buildScene();
        buildPdfInfo();
        buildFlowPane();
    }

    private void buildScene() {
        BooleanBinding finished = progressIndicator.visibleProperty().not();
        BooleanBinding resultVisible = finished.and(scrollPane.visibleProperty().not());

        resultTitle.setText(I18N.get("result.title"));
        resultTitle.getStyleClass().add("resultTitle");
        resultTitle.visibleProperty().bind(finished);
        resultTitle.managedProperty().bind(finished);

        resultBox.getChildren().addAll(buildResultCard(), buildResultButtons());
        resultBox.setAlignment(Pos.CENTER);
        resultBox.visibleProperty().bind(resultVisible);
        resultBox.managedProperty().bind(resultVisible);

        backToHome.setText(I18N.get("result.home"));
        backToHome.getStyleClass().addAll("linkButton", "homeLink");
        backToHome.visibleProperty().bind(finished);
        backToHome.managedProperty().bind(finished);
        backToHome.setOnAction(_ -> onHomeSelected.run());

        sceneContainer.setAlignment(Pos.CENTER);
        sceneContainer.getChildren().addAll(resultTitle,resultBox, progressIndicator, scrollPane, backToHome);

        progressIndicator.managedProperty().bind(progressIndicator.visibleProperty());
        progressIndicator.setVisible(false);
        sceneContainer.setVisible(false);
    }

    private VBox buildResultCard() {
        Region documentIcon = new Region();
        documentIcon.getStyleClass().add("resultIcon");

        fileName.getStyleClass().add("resultFileName");
        fileType.getStyleClass().add("resultSubtitle");
        HBox header = new HBox(16, documentIcon, new VBox(4, fileName, fileType));
        header.setAlignment(Pos.CENTER_LEFT);

        Region divider = new Region();
        divider.getStyleClass().add("resultDivider");

        Label processedLabel = new Label(I18N.get("result.processed"));
        processedLabel.getStyleClass().add("resultRowLabel");
        processedDocuments.getStyleClass().add("resultRowValue");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox processedRow = new HBox(processedLabel, spacer, processedDocuments);
        processedRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(20, header, divider, processedRow);
        card.getStyleClass().add("resultCard");
        return card;
    }

    private HBox buildResultButtons() {
        Region documentIcon = new Region();
        documentIcon.getStyleClass().add("buttonIcon");
        openDocument.setGraphic(documentIcon);
        openDocument.setText(I18N.get("result.open.document"));
        openDocument.getStyleClass().add("primaryButton");
        openDocument.managedProperty().bind(openDocument.visibleProperty());
        openDocument.setOnAction(_ -> FileService.openDefaultPdfViewer(outputDocument.getAbsolutePath()));

        openFolder.setText(I18N.get("result.open.folder"));
        openFolder.getStyleClass().add("secondaryButton");
        openFolder.setOnAction(_ -> FileService.openExplorer(outputDirectory));

        HBox buttons = new HBox(12, openDocument, openFolder);
        buttons.setAlignment(Pos.CENTER);
        return buttons;
    }

    private void buildPdfInfo() {
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setPadding(new Insets(70,10,10,10));

        scrollPane.managedProperty().bind(scrollPane.visibleProperty());
        scrollPane.setVisible(false);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    void setPdfInfoVisible() {
        scrollPane.setVisible(true);
    }

    void buildFlowPane() {
        flowPane.setAlignment(Pos.CENTER);
        flowPane.setHgap(30);
        flowPane.setVgap(30);

        scrollPane.setContent(flowPane);
    }

    void buildInfoCards(List<PdfInfoData> data) {
        flowPane.getChildren().clear();
        for (PdfInfoData d : data) {
            flowPane.getChildren().add(new PdfInfoCard(d));
        }
    }

    void start() {
        sceneContainer.setVisible(true);
        progressIndicator.setVisible(true);
    }

    void complete(OperationResult result) {
        if (result != null) {
            showResult(result);
        }
        progressIndicator.setVisible(false);
    }

    private void showResult(OperationResult result) {
        List<File> outputs = result.outputFiles();
        outputDirectory = result.outputDirectory();
        outputDocument = outputs.size() == 1 && outputs.getFirst().isFile() ? outputs.getFirst() : null;

        fileName.setText(outputs.size() == 1 ? outputs.getFirst().getName() : I18N.get("result.files", outputs.size()));
        fileType.setText(I18N.get(fileTypeKey(outputs)));
        processedDocuments.setText(String.valueOf(result.processedDocuments()));
        openDocument.setVisible(outputDocument != null);
    }

    private String fileTypeKey(List<File> outputs) {
        if (outputs.stream().anyMatch(File::isDirectory)) {
            return "result.type.images";
        }
        return outputs.size() == 1 ? "result.type.pdf" : "result.type.pdfs";
    }

    void hideScene() {
        sceneContainer.setVisible(false);
        scrollPane.setVisible(false);
        progressIndicator.setVisible(false);
    }

    boolean isSceneVisible() {
        return sceneContainer.isVisible();
    }

    VBox getSceneContainer() {
        return sceneContainer;
    }

    void setOnHomeSelected(Runnable callback) {
        this.onHomeSelected = callback;
    }

    ProgressIndicator getProgressIndicator() {
        return progressIndicator;
    }

}
