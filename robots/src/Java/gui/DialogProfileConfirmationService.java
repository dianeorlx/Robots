package gui;

import java.awt.Component;

import javax.swing.JOptionPane;

public final class DialogProfileConfirmationService
        implements ProfileConfirmationService {

    @Override
    public boolean confirmRestore(Component parent) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                "Найден сохранённый профиль. "
                        + "Восстановить его?",
                "Сохранённый профиль",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
}