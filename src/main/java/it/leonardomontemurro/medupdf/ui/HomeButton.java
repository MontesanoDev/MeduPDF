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

import it.leonardomontemurro.medupdf.PdfOperation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HomeButton extends Button {

    private final VBox content;
    private final double cardHeight;

    public HomeButton(PdfOperation icon, double mainWidth, double mainHeight){

        this.getStyleClass().add("homeButton");
        this.setAccessibleText(icon.getTitle());

        Region region = new Region();
        region.getStyleClass().add(icon.name().toLowerCase());
        region.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // The icons have different heights: a fixed box keeps the titles aligned.
        StackPane iconBox = new StackPane(region);
        iconBox.setAlignment(Pos.CENTER_LEFT);
        iconBox.setMinHeight(42);

        Label title = new Label(icon.getTitle());
        title.getStyleClass().add("homeTitle");
        title.setWrapText(true);
        VBox.setMargin(title, new Insets(10, 0, 6, 0));

        Label description = new Label(icon.getDescription());
        description.getStyleClass().add("homeDescription");
        description.setWrapText(true);

        content = new VBox(iconBox, title, description);
        cardHeight = mainHeight * 0.25;
        // Makes the grid ask for the height that fits the current width.
        this.setWrapText(true);
        this.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        this.setGraphic(content);
        this.setPrefWidth(mainWidth * 0.2);
        this.setMaxHeight(Double.MAX_VALUE);
    }

    @Override
    protected double computePrefHeight(double width) {
        double cardWidth = width < 0 ? getPrefWidth() : width;
        double contentHeight = content.prefHeight(cardWidth - horizontalInsets());
        return Math.max(cardHeight, contentHeight + getInsets().getTop() + getInsets().getBottom());
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        // The default skin sizes the graphic before the texts know where to wrap.
        content.resizeRelocate(getInsets().getLeft(), getInsets().getTop(), getWidth() - horizontalInsets(),
                getHeight() - getInsets().getTop() - getInsets().getBottom());
    }

    private double horizontalInsets() {
        return getInsets().getLeft() + getInsets().getRight();
    }
}
