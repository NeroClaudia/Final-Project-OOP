package com.example.tugasakhirpbo.util;

import javafx.scene.control.Dialog;

import java.net.URL;

/** Menerapkan stylesheet aplikasi ke dialog (Alert) agar tampilannya seragam. */
public final class GayaDialog {
    private static final URL STYLESHEET = GayaDialog.class.getResource("/com/example/tugasakhirpbo/app.css");

    private GayaDialog() {
    }

    public static void terapkan(Dialog<?> dialog) {
        if (STYLESHEET != null) {
            dialog.getDialogPane().getStylesheets().add(STYLESHEET.toExternalForm());
        }
    }
}
