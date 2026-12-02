package solitaire.recording;

import java.util.List;
import java.util.Objects;

import solitaire.model.Board;
import solitaire.model.BoardType;
import solitaire.model.GameEvent;
import solitaire.model.GameMode;

/**
 * GameRecording
 */
public final class GameRecording {
    private final GameMode mode;
    private final BoardType type;
    private final int size;
    private final List<GameEvent> events;

    public GameRecording(GameMode mode, BoardType type, int size, List<GameEvent> events) {
        if (!Board.isValidSize(size)) {
            throw new IllegalArgumentException("Invalid board size: " + size);
        }
        this.mode = Objects.requireNonNull(mode, "mode");
        this.type = Objects.requireNonNull(type, "type");
        this.size = size;
        this.events = List.copyOf(events);
    }

    public GameMode getMode() {
        return mode;
    }

    public BoardType getType() {
        return type;
    }

    public int getSize() {
        return size;
    }

    public List<GameEvent> getEvents() {
        return events;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GameRecording other)) {
            return false;
        }
        return mode == other.mode && type == other.type && size == other.size && events.equals(other.events);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mode, type, size, events);
    }

    @Override
    public String toString() {
        return mode + " " + type + " " + size + " " + events;
    }
}