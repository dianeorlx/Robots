package gui;

import java.awt.Component;

import javax.swing.JOptionPane;

public final class DialogCloseConfirmationService
        implements CloseConfirmationService {

    @Override
    public boolean confirm(Component parent, String title) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                "Закрыть окно \"" + title + "\"?",
                "Подтверждение закрытия",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
}