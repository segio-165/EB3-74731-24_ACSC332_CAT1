
package com.ndagani.app;

import javax.swing.SwingUtilities;

public class BackOfficeTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            BackOfficeFrame frame = new BackOfficeFrame();
            frame.setVisible(true);
        });
    }
}

