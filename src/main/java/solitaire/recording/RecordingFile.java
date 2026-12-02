package solitaire.recording;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import solitaire.model.BoardType;
import solitaire.model.GameEvent;
import solitaire.model.GameMode;
import solitaire.model.MoveEvent;
import solitaire.model.Position;
import solitaire.model.RandomizeEvent;

/**
 * Saves and loads a recording as a plaint text file. Positions are row,column
 * 
 * MODE MANUAL
 * BOARD ENGLISH 7
 * MOVE 1,3 3,3
 * RANDOMIZE 0,2 2,4 3,3 4,4
 */
public class RecordingFile {
    private static final String MODE = "MODE";
    private static final String BOARD = "BOARD";
    private static final String MOVE = "MOVE";
    private static final String RANDOMIZE = "RANDOMIZE";

    private final Path path;

    public RecordingFile(Path path) {
        this.path = path;
    }

    public Path getPath() {
        return path;
    }

    /**
     * Writes recording to file
     */
    public void save(GameRecording recording) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(MODE + " " + recording.getMode());
        lines.add(BOARD + " " + recording.getType() + " " + recording.getSize());
        for (GameEvent event : recording.getEvents()) {
            lines.add(formatEvent(event));
        }
        Files.write(path, lines);
    }

    public GameRecording load() throws IOException {
        List<String> lines = Files.readAllLines(path);
        if (lines.size() < 2) {
            throw new IOException("Not a valid recording");
        }
        try {
            String[] modeLine = lines.get(0).split(" ");
            if (modeLine.length != 2 || !modeLine[0].equals(MODE)) {
                throw new IllegalArgumentException("Bad MODE line: " + lines.get(0));
            }
            String[] boardLine = lines.get(1).split(" ");
            if (boardLine.length != 3 || !boardLine[0].equals(BOARD)) {
                throw new IllegalArgumentException("Bad BOARD line: " + lines.get(1));
            }
            GameMode mode = GameMode.valueOf(modeLine[1]);
            BoardType type = BoardType.valueOf(boardLine[1]);
            int size = Integer.parseInt(boardLine[2]);

            List<GameEvent> events = new ArrayList<>();
            for (int i = 2; i < lines.size(); i++) {
                events.add(parseEvent(lines.get(i)));
            }
            return new GameRecording(mode, type, size, events);
        } catch (IllegalArgumentException e) {
            throw new IOException("Not a valid recording: " + e.getMessage(), e);
        }
    }

    private static String formatEvent(GameEvent event) {
        if (event instanceof MoveEvent) {
            MoveEvent move = (MoveEvent) event;
            return MOVE + " " + formatPosition(move.getFrom()) + " " + formatPosition(move.getTo());
        }
        if (event instanceof RandomizeEvent) {
            RandomizeEvent randomize = (RandomizeEvent) event;
            String line = RANDOMIZE;
            for (Position peg : randomize.getPegs()) {
                line = line + " " + formatPosition(peg);
            }
            return line;
        }
        throw new IllegalArgumentException("Unknown event type: " + event);
    }

    private static String formatPosition(Position position) {
        return position.getRow() + "," + position.getCol();
    }

    private static GameEvent parseEvent(String line) {
        String[] parts = line.split(" ");
        if (parts[0].equals(MOVE)) {
            if (parts.length != 3) {
                throw new IllegalArgumentException("A MOVE line needs two positions: " + line);
            }
            return new MoveEvent(parsePosition(parts[1]), parsePosition(parts[2]));
        }
        if (parts[0].equals(RANDOMIZE)) {
            if (parts.length < 2) {
                throw new IllegalArgumentException("A RANDOMIZE line needs at least one position: " + line);
            }
            List<Position> pegs = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                pegs.add(parsePosition(parts[i]));
            }
            return new RandomizeEvent(pegs);
        }
        throw new IllegalArgumentException("Unkown line: " + line);
    }

    private static Position parsePosition(String text) {
        String[] parts = text.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Bad Position: " + text);
        }
        int row = Integer.parseInt(parts[0]);
        int col = Integer.parseInt(parts[1]);
        return new Position(row, col);
    }

}