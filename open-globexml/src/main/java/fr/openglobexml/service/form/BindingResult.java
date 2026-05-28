package fr.openglobexml.service.form;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultat d'une operation de binding de formulaire.
 */
public class BindingResult {

    private boolean changed;
    private List<String> messages;

    public BindingResult() {
        this.messages = new ArrayList<>();
    }

    public void markChanged() {
        this.changed = true;
    }

    public void addMessage(String message) {
        String cleanMessage = FormValueParser.clean(message);
        if (cleanMessage != null) {
            messages.add(cleanMessage);
        }
    }

    public boolean hasMessages() {
        return messages != null && !messages.isEmpty();
    }

    public boolean isChanged() {
        return changed;
    }

    public void setChanged(boolean changed) {
        this.changed = changed;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages != null ? messages : new ArrayList<>();
    }
}
