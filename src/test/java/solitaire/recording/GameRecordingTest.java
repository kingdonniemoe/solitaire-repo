package solitaire.recording;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import solitaire.model.BoardType;
import solitaire.model.GameEvent;
import solitaire.model.GameMode;
import solitaire.model.MoveEvent;
import solitaire.model.Position;

class GameRecordingTest {

    @Test
    void invalidBoardSizeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameRecording(GameMode.MANUAL, BoardType.ENGLISH, 8, List.of()));
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheRecording() {
        List<GameEvent> events = new ArrayList<>();
        events.add(new MoveEvent(new Position(1, 3), new Position(3, 3)));
        GameRecording recording = new GameRecording(GameMode.MANUAL, BoardType.ENGLISH, 7, events);

        events.clear();

        assertEquals(1, recording.getEvents().size());
    }
}