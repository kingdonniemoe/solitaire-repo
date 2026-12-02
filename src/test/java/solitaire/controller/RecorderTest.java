package solitaire.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import solitaire.model.BoardType;
import solitaire.model.GameEvent;
import solitaire.model.GameMode;
import solitaire.model.MoveEvent;
import solitaire.model.Position;
import solitaire.recording.RecordingFile;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecorderTest {

    private static final List<GameEvent> ONE_MOVE = List.of(new MoveEvent(new Position(1, 3), new Position(3, 3)));

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("recording.txt");
    }

    @Test
    void notRecordingUntilStarted() {
        Recorder recorder = new Recorder(new RecordingFile(file()));

        assertFalse(recorder.isRecording());
        assertTrue(recorder.save(ONE_MOVE));
        assertFalse(Files.exists(file()));
    }

    @Test
    void saveWritesTheSetupAndEventsWhileRecording() throws IOException {
        Recorder recorder = new Recorder(new RecordingFile(file()));

        recorder.start(GameMode.MANUAL, BoardType.ENGLISH, 7);
        assertTrue(recorder.save(ONE_MOVE));

        assertEquals(List.of("MODE MANUAL", "BOARD ENGLISH 7", "MOVE 1,3 3,3"), Files.readAllLines(file()));
    }

    @Test
    void stopEndsRecording() {
        Recorder recorder = new Recorder(new RecordingFile(file()));
        recorder.start(GameMode.MANUAL, BoardType.ENGLISH, 7);

        recorder.stop();
        recorder.save(ONE_MOVE);

        assertFalse(recorder.isRecording());
        assertFalse(Files.exists(file()));
    }

    @Test
    void failedSaveReturnsFalseAndStopsRecording() {
        Recorder recorder = new Recorder(new RecordingFile(folder));
        recorder.start(GameMode.MANUAL, BoardType.ENGLISH, 7);

        assertFalse(recorder.save(ONE_MOVE));
        assertFalse(recorder.isRecording());
    }
}
