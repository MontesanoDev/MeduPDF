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

import it.leonardomontemurro.medupdf.core.OutputTarget;
import it.leonardomontemurro.medupdf.util.I18N;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

import java.io.File;

public class OutputField extends VBox {

    private final TextField fileName = new TextField();
    private final Button folderButton = new Button();
    private File directory;

    public OutputField() {
        super(15);
        buildFileName();
        buildFolderButton();
        this.getChildren().addAll(fileName, folderButton);
        this.setPadding(new Insets(0, 20, 15, 20));
        this.managedProperty().bind(this.visibleProperty());
        this.setVisible(false);
    }

    private void buildFileName() {
        fileName.setAlignment(Pos.CENTER);
        fileName.setPromptText(I18N.get("ui.output.name"));
        // Characters that Windows does not allow in file names.
        fileName.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("[^\\\\/:*?\"<>|\\p{Cntrl}]*") ? change : null));
    }

    private void buildFolderButton() {
        folderButton.getStyleClass().addAll("secondaryButton", "operationButton");
        folderButton.setMaxWidth(Double.MAX_VALUE);
        folderButton.setMnemonicParsing(false);
        folderButton.setTextOverrun(OverrunStyle.LEADING_ELLIPSIS);
        setDirectory(null);
    }

    void setDirectory(File directory) {
        this.directory = directory;
        folderButton.setText(directory == null ? I18N.get("ui.output.current") : directory.getAbsolutePath());
        folderButton.setTooltip(new Tooltip(directory == null ? I18N.get("ui.output.folder") : directory.getAbsolutePath()));
    }

    void setOnChooseFolder(Runnable callback) {
        folderButton.setOnAction(_ -> callback.run());
    }

    OutputTarget getTarget() {
        return new OutputTarget(directory, fileName.getText());
    }

    void clear() {
        fileName.clear();
        setDirectory(null);
    }
}
