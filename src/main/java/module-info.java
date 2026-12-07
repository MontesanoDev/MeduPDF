module it.leonardomontemurro.medupdf {
    requires javafx.controls;

    requires atlantafx.base;
    requires org.apache.pdfbox;
    requires org.apache.pdfbox.io;
    requires java.desktop;

    exports it.leonardomontemurro.medupdf;
    exports it.leonardomontemurro.medupdf.ui;
    exports it.leonardomontemurro.medupdf.core;
    exports it.leonardomontemurro.medupdf.util;
}