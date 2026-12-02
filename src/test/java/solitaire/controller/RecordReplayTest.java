package solitaire.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import solitaire.model.Board;
import solitaire.model.BoardType;
import solitaire.model.Cell;
import solitaire.model.GameMode;
import solitaire.model.Move;
import solitaire.model.Position;
import solitaire.model.ReplayGame;
import solitaire.recording.RecordingFile;

class RecordReplayTest {

    private static final Position FROM = new Position(1, 3);
    private static final Position CENTER = new Position(3, 3);

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("recording.txt");
    }

    private GameController newController() {
        return new GameController(new RecordingFile(file()));
    }

    @Test
    void nothingIsSavedWhenRecordingIsOff() {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, false);
        makeFirstMove(controller);

        assertFalse(controller.isRecording());
        assertFalse(Files.exists(file()));
    }

    @Test
    void startingARecordedGameSavesTheSetup() throws IOException {
        GameController controller = newController();

        controller.newGame(BoardType.HEXAGON, "9", GameMode.MANUAL, true);

        assertTrue(controller.isRecording());
        assertEquals(List.of("MODE MANUAL", "BOARD HEXAGON 9"), Files.readAllLines(file()));
    }

    @Test
    void manualMoveIsSaved() throws IOException {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);

        makeFirstMove(controller);

        assertEquals(List.of("MODE MANUAL", "BOARD ENGLISH 7", "MOVE 1,3 3,3"), Files.readAllLines(file()));
    }

    @Test
    void randomizeIsSaved() throws IOException {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);

        controller.randomize();

        List<String> lines = Files.readAllLines(file());
        assertEquals(3, lines.size());
        assertTrue(lines.get(2).startsWith("RANDOMIZE "));
    }

    @Test
    void everyAutomatedMoveIsSaved() throws IOException {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.AUTOMATED, true);

        while (controller.step()) {
        }

        int moves = 32 - controller.getGame().getPegsLeft();
        assertEquals(2 + moves, Files.readAllLines(file()).size());
    }

    @Test
    void unrecordedGameLeavesTheEarlierRecordingAlone() throws IOException {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);
        makeFirstMove(controller);
        List<String> saved = Files.readAllLines(file());

        controller.newGame(BoardType.DIAMOND, "5", GameMode.MANUAL, false);
        controller.randomize();

        assertEquals(saved, Files.readAllLines(file()));
    }

    @Test
    void saveFailureShowsAnErrorAndStopsRecording() {
        GameController controller = new GameController(new RecordingFile(folder));

        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);

        assertEquals(GameController.SAVE_ERROR, controller.getMessage());
        assertFalse(controller.isRecording());
    }

    @Test
    void manualGameReplaysToTheSameEnd() {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);
        playManualGameToTheEnd(controller, false);

        assertReplayMatchesOriginal(controller);
    }

    @Test
    void manualGameWithRandomizeReplaysToTheSameEnd() {
        GameController controller = newController();
        controller.newGame(BoardType.HEXAGON, "7", GameMode.MANUAL, true);
        playManualGameToTheEnd(controller, true);

        assertReplayMatchesOriginal(controller);
    }

    @Test
    void automatedGameReplaysToTheSameEnd() {
        GameController controller = newController();
        controller.newGame(BoardType.DIAMOND, "7", GameMode.AUTOMATED, true);
        while (controller.step()) {
        }

        assertReplayMatchesOriginal(controller);
    }

    @Test
    void replayStartsFromTheRecordedBoard() {
        GameController controller = newController();
        controller.newGame(BoardType.DIAMOND, "9", GameMode.AUTOMATED, true);
        controller.step();

        controller.newGame(BoardType.ENGLISH, "5", GameMode.MANUAL, false);
        assertTrue(controller.replay());

        assertTrue(controller.getGame() instanceof ReplayGame);
        assertEquals(9, controller.getGame().getBoard().getSize());
        assertEquals(40, controller.getGame().getPegsLeft());
        assertEquals(GameMode.AUTOMATED, controller.getMode());
        assertTrue(controller.isSelfPlaying());
    }

    @Test
    void clicksAndRandomizeDoNothingDuringAReplay() {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);
        controller.replay();

        makeFirstMove(controller);

        assertEquals(32, controller.getGame().getPegsLeft());
        assertFalse(controller.canRandomize());
        assertFalse(controller.randomize());
    }

    @Test
    void newGameEndsAReplay() {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);
        makeFirstMove(controller);
        controller.replay();

        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, false);

        assertFalse(controller.getGame() instanceof ReplayGame);
        assertFalse(controller.isSelfPlaying());
        assertFalse(controller.step());
    }

    @Test
    void replayOfAnUnfinishedGameSaysSo() {
        GameController controller = newController();
        controller.newGame(BoardType.ENGLISH, "7", GameMode.MANUAL, true);
        makeFirstMove(controller);
        controller.replay();

        assertTrue(controller.step());
        assertFalse(controller.isSelfPlaying());
        assertEquals(GameController.REPLAY_ENDED_EARLY, controller.getMessage());
    }

    @Test
    void missingRecordingShowsAnErrorAndKeepsTheGame() {
        GameController controller = newController();
        makeFirstMove(controller);

        assertFalse(controller.replay());

        assertEquals(GameController.REPLAY_ERROR, controller.getMessage());
        assertEquals(31, controller.getGame().getPegsLeft());
    }

    @Test
    void damagedRecordingShowsAnError() throws IOException {
        GameController controller = newController();
        Files.writeString(file(), "not a recording");

        assertFalse(controller.replay());
        assertEquals(GameController.REPLAY_ERROR, controller.getMessage());
    }

    @Test
    void illegalRecordedMoveStopsTheReplay() throws IOException {
        GameController controller = newController();
        Files.write(file(), List.of("MODE MANUAL", "BOARD ENGLISH 7", "MOVE 0,0 3,3"));
        controller.replay();

        assertFalse(controller.step());
        assertEquals(GameController.REPLAY_ERROR, controller.getMessage());
    }

    private static void makeFirstMove(GameController controller) {
        controller.handleClick(FROM);
        controller.handleClick(CENTER);
    }

    private static void playManualGameToTheEnd(GameController controller, boolean useRandomize) {
        Random picker = new Random(5);
        int turn = 0;
        while (!controller.getGame().isGameOver()) {
            turn++;
            if (useRandomize && turn % 4 == 0) {
                controller.randomize();
            } else {
                List<Move> moves = controller.getGame().getValidMoves();
                Move move = moves.get(picker.nextInt(moves.size()));
                controller.handleClick(move.getFrom());
                controller.handleClick(move.getTo());
            }
        }
    }

    private static void assertReplayMatchesOriginal(GameController controller) {
        List<Cell> originalBoard = cells(controller.getGame().getBoard());
        String originalEnding = controller.getMessage();

        assertTrue(controller.replay());
        while (controller.step()) {
        }

        assertEquals(originalBoard, cells(controller.getGame().getBoard()));
        assertEquals(originalEnding, controller.getMessage());
        assertTrue(originalEnding.startsWith("Game Over"));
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