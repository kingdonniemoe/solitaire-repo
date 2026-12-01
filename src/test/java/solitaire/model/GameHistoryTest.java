package solitaire.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class GameHistoryTest {
    private static final Position FROM = new Position(1, 3);
    private static final Position CENTER = new Position(3, 3);

    private ManualGame newEnglishGame() {
        return new ManualGame(BoardFactory.create(BoardType.ENGLISH, 7), new Random(42));
    }

    @Test
    void newGameHasNoHistory() {
        assertTrue(newEnglishGame().getHistory().isEmpty());
    }

    @Test
    void validMoveAddsOneMoveEvent() {
        ManualGame game = newEnglishGame();

        game.makeMove(FROM, CENTER);

        assertEquals(List.of(new MoveEvent(FROM, CENTER)), game.getHistory());
    }

    @Test
    void invalidMoveAddsNothing() {
        ManualGame game = newEnglishGame();

        game.makeMove(new Position(0, 3), CENTER);

        assertTrue(game.getHistory().isEmpty());
    }

    @Test
    void historyCannotBeChangedFromOutside() {
        ManualGame game = newEnglishGame();
        game.makeMove(FROM, CENTER);

        assertThrows(UnsupportedOperationException.class, () -> game.getHistory().clear());
        assertEquals(1, game.getHistory().size());
    }

    @Test
    void everyAutomatedMoveIsRecorded() {
        AutomatedGame game = new AutomatedGame(BoardFactory.create(BoardType.ENGLISH, 7), new Random(7));

        while (game.playNext()) {
            // play to the end
        }

        assertEquals(32 - game.getPegsLeft(), game.getHistory().size());
        game.getHistory().forEach(event -> assertInstanceOf(MoveEvent.class, event));
    }

    @Test
    void randomizeRecordsWhereThePegsEndedUp() {
        ManualGame game = newEnglishGame();
        game.makeMove(FROM, CENTER);

        game.randomize();

        List<GameEvent> history = game.getHistory();
        assertEquals(2, history.size());
        RandomizeEvent randomize = assertInstanceOf(RandomizeEvent.class, history.get(1));
        assertEquals(pegsOn(game.getBoard()), randomize.getPegs());
    }

    private static List<Position> pegsOn(Board board) {
        List<Position> pegs = new ArrayList<>();
        for (Position hole : board.getHoles()) {
            if (board.getCell(hole) == Cell.PEG) {
                pegs.add(hole);
            }
        }
        return pegs;
    }
}