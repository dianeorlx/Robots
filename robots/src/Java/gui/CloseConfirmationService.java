package gui;

import java.awt.Component;

public interface CloseConfirmationService {
    boolean confirm(Component parent, String title);
}