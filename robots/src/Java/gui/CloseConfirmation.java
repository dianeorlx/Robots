package gui;

import java.awt.Component;

import javax.swing.JOptionPane;

final class CloseConfirmation {
    private CloseConfirmation() {
    }

    static boolean confirmClose(Component parent, String windowTitle) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                "Закрыть окно \"" + windowTitle + "\"?",
                "Подтверждение закрытия",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
}