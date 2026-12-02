package solitaire.controller;

import java.io.IOException;
import java.nio.file.Path;

import solitaire.model.Board;
import solitaire.model.BoardFactory;
import solitaire.model.BoardType;
import solitaire.model.GameFactory;
import solitaire.model.GameMode;
import solitaire.model.SolitaireGame;
import solitaire.model.Position;
import solitaire.model.ReplayGame;
import solitaire.model.SelfPlaying;
import solitaire.model.ManualGame;
import solitaire.recording.GameRecording;
import solitaire.recording.RecordingFile;

/**
 * 
 * GameController class is used to keep model and ui packages seperated and acts
 * as the interface between the two for communication.
 */
public class GameController {
    public static final String SIZE_ERROR = "Board size must be an odd number from " + Board.MIN_SIZE + " to "
            + Board.MAX_SIZE;
    public static final String INVALID_MOVE = "Invalid move";
    public static final String SAVE_ERROR = "Could not save recording";
    public static final String REPLAY_ERROR = "Could not replay";
    public static final String REPLAY_ENDED_EARLY = "Replay finished before recorded game was over";

    private final RecordingFile recordingFile;
    private final Recorder recorder;
    private SolitaireGame game;
    private GameMode mode;
    private Position selected;
    private String message = "";

    public GameController() {
        this(new RecordingFile(Path.of("solitaire-recording.txt")));
    }

    public GameController(RecordingFile recordingFile) {
        this.recordingFile = recordingFile;
        this.recorder = new Recorder(recordingFile);
        start(BoardType.ENGLISH, Board.DEFAULT_SIZE, GameMode.MANUAL);
    }

    public boolean newGame(BoardType type, String sizeText) {
        return newGame(type, sizeText, GameMode.MANUAL);
    }

    public boolean newGame(BoardType type, String sizeText, GameMode mode) {
        return newGame(type, sizeText, mode, false);
    }

    public boolean newGame(BoardType type, String sizeText, GameMode mode, boolean record) {
        Integer size = parseSize(sizeText);

        if (size == null || !Board.isValidSize(size)) {
            message = SIZE_ERROR;
            return false;
        }

        start(type, size, mode);
        if (record) {
            recorder.start(mode, type, size);
            saveRecording();
        }
        return true;
    }

    public void handleClick(Position clicked) {
        if (!(game instanceof ManualGame manual) || manual.isGameOver()) {
            return;
        }

        switch (game.getBoard().getCell(clicked)) {
            case PEG -> toggleSelection(clicked);
            case EMPTY -> tryMoveTo(manual, clicked);
            case INVALID -> {
            }
        }
    }

    public SolitaireGame getGame() {
        return game;
    }

    public Position getSelected() {
        return selected;
    }

    public String getMessage() {
        return message;
    }

    public GameMode getMode() {
        return mode;
    }

    public boolean isRecording() {
        return recorder.isRecording();
    }

    private void start(BoardType type, int size, GameMode mode) {
        this.game = GameFactory.create(mode, BoardFactory.create(type, size));
        this.mode = mode;
        recorder.stop();
        selected = null;
        message = "";
    }

    private void toggleSelection(Position peg) {
        selected = peg.equals(selected) ? null : peg;
        message = "";
    }

    private void tryMoveTo(ManualGame manual, Position hole) {
        if (selected == null) {
            return;
        }
        if (manual.makeMove(selected, hole)) {
            selected = null;
            message = manual.isGameOver() ? gameOverMessage() : "";
            saveRecording();
        } else {
            message = INVALID_MOVE;
        }
    }

    private String gameOverMessage() {
        int pegs = game.getPegsLeft();
        return "Game Over: " + pegs + (pegs == 1 ? " peg" : " pegs") + " left. Rating: " + game.getRating().getLabel();
    }

    private static Integer parseSize(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean step() {
        if (!(game instanceof SelfPlaying)) {
            return false;
        }
        SelfPlaying selfPlaying = (SelfPlaying) game;
        boolean played = false;
        if (selfPlaying.hasNext()) {
            try {
                played = selfPlaying.playNext();
            } catch (IllegalStateException e) {
                message = REPLAY_ERROR;
                return false;
            }
            saveRecording();
        }
        if (game.isGameOver()) {
            message = gameOverMessage();
        } else if (game instanceof ReplayGame) {
            if (selfPlaying.hasNext()) {
                message = "Replaying, pegs left: " + game.getPegsLeft();
            } else {
                message = REPLAY_ENDED_EARLY;
            }
        }
        return played;
    }

    public boolean randomize() {
        if (!(game instanceof ManualGame manual) || !manual.randomize()) {
            return false;
        }
        selected = null;
        message = "";
        saveRecording();
        return true;
    }

    public boolean canRandomize() {
        return game instanceof ManualGame && !game.isGameOver();
    }

    public boolean isSelfPlaying() {
        if (!(game instanceof SelfPlaying)) {
            return false;
        }
        SelfPlaying selfPlaying = (SelfPlaying) game;
        return selfPlaying.hasNext();
    }

    public boolean replay() {
        GameRecording recording;
        try {
            recording = recordingFile.load();
        } catch (IOException e) {
            message = REPLAY_ERROR;
            return false;
        }
        Board board = BoardFactory.create(recording.getType(), recording.getSize());
        game = new ReplayGame(board, recording.getEvents());
        mode = recording.getMode();
        recorder.stop();
        selected = null;
        message = "Replaying a recorded " + recording.getMode().name().toLowerCase() + " game";
        return true;
    }

    private void saveRecording() {
        if (!recorder.save(game.getHistory())) {
            message = SAVE_ERROR;
        }
    }
}