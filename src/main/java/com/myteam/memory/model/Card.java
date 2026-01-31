package com.myteam.memory.model;

/**
 * Represents a card with an identifier and associated icon key.
 */
public class Card {
    private final int id;
    private final String iconKey;
    private boolean faceUp;
    private boolean matched;

    /**
     * Creates a card with the given id and icon resource key.
     *
     * @param id      unique pair identifier
     * @param iconKey icon resource key
     */
    public Card(final int id, final String iconKey) {
        this.id = id;
        this.iconKey = iconKey;
        this.faceUp = false;
        this.matched = false;
    }

    public int getId() {
        return id;
    }

    public String getIconKey() {
        return iconKey;
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public void setFaceUp(final boolean faceUp) {
        this.faceUp = faceUp;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(final boolean matched) {
        this.matched = matched;
    }
}


