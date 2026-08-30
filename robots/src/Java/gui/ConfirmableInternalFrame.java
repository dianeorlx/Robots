package gui;

import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

import javax.swing.JInternalFrame;

public abstract class ConfirmableInternalFrame
        extends JInternalFrame {

    private final CloseConfirmationService confirmationService;

    protected ConfirmableInternalFrame(
            String title,
            boolean resizable,
            boolean closable,
            boolean maximizable,
            boolean iconifiable
    ) {
        this(
                title,
                resizable,
                closable,
                maximizable,
                iconifiable,
                new DialogCloseConfirmationService()
        );
    }

    protected ConfirmableInternalFrame(
            String title,
            boolean resizable,
            boolean closable,
            boolean maximizable,
            boolean iconifiable,
            CloseConfirmationService confirmationService
    ) {
        super(
                title,
                resizable,
                closable,
                maximizable,
                iconifiable
        );

        this.confirmationService = confirmationService;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameClosing(
                    InternalFrameEvent event
            ) {
                closeWithConfirmation();
            }
        });
    }

    void closeWithConfirmation() {
        if (confirmationService.confirm(this, getTitle())) {
            dispose();
        }
    }
}