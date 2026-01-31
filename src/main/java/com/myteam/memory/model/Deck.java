package com.myteam.memory.model;

import com.myteam.memory.util.ResourceLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Creates and shuffles cards for a grid.
 */
public class Deck {
    private final List<Card> cards;

    /**
     * Builds a shuffled deck for the given grid using provided theme name.
     *
     * @param rows           row count
     * @param cols           column count
     * @param theme          theme name
     * @param resourceLoader resource loader for icon paths
     */
    public Deck(final int rows, final int cols, final String theme, final ResourceLoader resourceLoader) {
        int pairCount = rows * cols / 2;
        List<Card> generated = new ArrayList<>(rows * cols);
        for (int i = 0; i < pairCount; i++) {
            String iconKey = resourceLoader.resolveIconPath(theme, i);
            generated.add(new Card(i, iconKey));
            generated.add(new Card(i, iconKey));
        }
        Collections.shuffle(generated);
        this.cards = generated;
    }

    /**
     * Returns an immutable copy of the deck list.
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }
}


