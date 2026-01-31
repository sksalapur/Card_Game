package com.myteam.memory.model;

import com.myteam.memory.util.ResourceLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameModelTest {
    private GameModel model;

    @BeforeEach
    void setup() {
        model = new GameModel(new ResourceLoader());
        model.startGame(2, 2, "theme1");
    }

    @Test
    void testStartGameCreatesGrid() {
        assertEquals(4, model.getGridSnapshot().length);
        assertEquals(0, model.getMoveCount());
    }

    @Test
    void testStartGameSupportsDifferentSizes() {
        model.startGame(4, 4, "theme1");
        assertEquals(16, model.getGridSnapshot().length);
        model.startGame(6, 6, "theme1");
        assertEquals(36, model.getGridSnapshot().length);
    }

    @Test
    void testFlipMatchingPairWins() {
        Card[] cards = model.getGridSnapshot();
        int cols = model.getCols();
        // Match first pair
        int firstPair1 = -1;
        int firstPair2 = -1;
        int firstId = -1;
        for (int i = 0; i < cards.length; i++) {
            for (int j = i + 1; j < cards.length; j++) {
                if (cards[i].getId() == cards[j].getId()) {
                    firstPair1 = i;
                    firstPair2 = j;
                    firstId = cards[i].getId();
                    break;
                }
            }
            if (firstPair1 != -1) break;
        }
        model.flipCard(firstPair1 / cols, firstPair1 % cols);
        model.flipCard(firstPair2 / cols, firstPair2 % cols);
        // Match second pair
        int secondPair1 = -1;
        int secondPair2 = -1;
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].getId() == firstId) continue; // Skip already matched
            for (int j = i + 1; j < cards.length; j++) {
                if (cards[j].getId() == firstId) continue; // Skip already matched
                if (cards[i].getId() == cards[j].getId()) {
                    secondPair1 = i;
                    secondPair2 = j;
                    break;
                }
            }
            if (secondPair1 != -1) break;
        }
        model.flipCard(secondPair1 / cols, secondPair1 % cols);
        model.flipCard(secondPair2 / cols, secondPair2 % cols);
        assertTrue(model.isGameOver());
    }

    @Test
    void testFlipSameCardTwiceDoesNotCountMove() {
        model.flipCard(0, 0);
        model.flipCard(0, 0);
        assertEquals(0, model.getMoveCount());
    }

    @Test
    void testMoveCountIncrementsOnSecondCardOnly() {
        model.flipCard(0, 0);
        model.flipCard(0, 1);
        assertEquals(1, model.getMoveCount());
    }

    @Test
    void testNonMatchDoesNotEndGame() {
        Card[] cards = model.getGridSnapshot();
        int first = 0;
        int second = 1;
        if (cards[first].getId() == cards[second].getId()) {
            second = 2;
        }
        model.flipCard(first / model.getCols(), first % model.getCols());
        model.flipCard(second / model.getCols(), second % model.getCols());
        assertTrue(!model.isGameOver());
    }
}

