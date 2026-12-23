package view;

import javax.swing.event.*;

public class SimpleDocumentListener
        implements DocumentListener {

    private final Runnable run;

    public SimpleDocumentListener(Runnable r) {
        run = r;
    }

    public void insertUpdate(DocumentEvent e) {
        run.run();
    }

    public void removeUpdate(DocumentEvent e) {
        run.run();
    }

    public void changedUpdate(DocumentEvent e) {
        run.run();
    }
}