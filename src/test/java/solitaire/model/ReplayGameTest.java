package solitaire.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ReplayGameTest {

    @Test
    void manualGameWithRandomizeReplaysToTheSameBoard() {
        ManualGame original = new ManualGame(BoardFactory.create(BoardType.ENGLISH, 7), new Random(1));
        Random picker = new Random(2);
        int turn = 0;
        while (!original.isGameOver()) {
            if (turn++ % 5 == 4) {
                original.randomize();
            } else {
                List<Move> moves = original.getValidMoves();
                Move move = moves.get(picker.nextInt(moves.size()));
                original.makeMove(move.getFrom(), move.getTo());
            }
        }

        ReplayGame replay = replayOf(original, BoardType.ENGLISH, 7);

        assertEquals(cells(original.getBoard()), cells(replay.getBoard()));
        assertEquals(original.getHistory(), replay.getHistory());
        assertTrue(replay.isGameOver());
        assertEquals(original.getRating(), replay.getRating());
    }

    @Test
    void automatedGameReplaysToTheSameBoard() {
        AutomatedGame original = new AutomatedGame(BoardFactory.create(BoardType.DIAMOND, 7), new Random(3));
        while (original.playNext()) {
            // play to the end
        }

        ReplayGame replay = replayOf(original, BoardType.DIAMOND, 7);

        assertEquals(cells(original.getBoard()), cells(replay.getBoard()));
        assertEquals(original.getRating(), replay.getRating());
    }

    @Test
    void replayStopsAfterTheLastEvent() {
        Position from = new Position(1, 3);
        Position center = new Position(3, 3);
        ReplayGame replay = new ReplayGame(BoardFactory.create(BoardType.ENGLISH, 7),
                List.of(new MoveEvent(from, center)));

        assertTrue(replay.hasNext());
        assertTrue(replay.playNext());
        assertFalse(replay.hasNext());
        assertFalse(replay.playNext());
        assertEquals(31, replay.getPegsLeft());
    }

    @Test
    void illegalRecordedMoveIsRejected() {
        ReplayGame replay = new ReplayGame(BoardFactory.create(BoardType.ENGLISH, 7),
                List.of(new MoveEvent(new Position(0, 3), new Position(3, 3))));

        assertThrows(IllegalStateException.class, replay::playNext);
    }

    @Test
    void randomizeThatChangesThePegCountIsRejected() {
        ReplayGame replay = new ReplayGame(BoardFactory.create(BoardType.ENGLISH, 7),
                List.of(new RandomizeEvent(List.of(new Position(3, 3)))));

        assertThrows(IllegalStateException.class, replay::playNext);
    }

    /**
     * A fresh board of the same type and size, with the original's history played
     * back to the end.
     */
    private static ReplayGame replayOf(SolitaireGame original, BoardType type, int size) {
        ReplayGame replay = new ReplayGame(BoardFactory.create(type, size), original.getHistory());
        while (replay.playNext()) {
            // replay every event
        }
        return replay;
    }

    private static List<Cell> cells(Board board) {
        List<Cell> cells = new ArrayList<>();
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                cells.add(board.getCell(new Position(row, col)));
            }
        }
        return cells;
    }
}