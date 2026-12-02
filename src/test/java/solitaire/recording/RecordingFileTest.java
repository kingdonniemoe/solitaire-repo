package solitaire.recording;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import solitaire.model.BoardType;
import solitaire.model.GameMode;
import solitaire.model.MoveEvent;
import solitaire.model.Position;
import solitaire.model.RandomizeEvent;

class RecordingFileTest {

    @TempDir
    Path folder;

    private static final GameRecording RECORDING = new GameRecording(GameMode.MANUAL, BoardType.ENGLISH, 7,
            List.of(new MoveEvent(new Position(1, 3), new Position(3, 3)),
                    new RandomizeEvent(List.of(new Position(0, 2), new Position(3, 3)))));

    private RecordingFile file() {
        return new RecordingFile(folder.resolve("recording.txt"));
    }

    @Test
    void savedRecordingLoadsBackTheSame() throws IOException {
        RecordingFile file = file();

        file.save(RECORDING);

        assertEquals(RECORDING, file.load());
    }

    @Test
    void fileIsOneReadableLinePerItem() throws IOException {
        RecordingFile file = file();

        file.save(RECORDING);

        assertEquals(List.of("MODE MANUAL", "BOARD ENGLISH 7", "MOVE 1,3 3,3", "RANDOMIZE 0,2 3,3"),
                Files.readAllLines(file.getPath()));
    }

    @Test
    void recordingWithNoEventsLoadsBack() throws IOException {
        RecordingFile file = file();
        GameRecording empty = new GameRecording(GameMode.AUTOMATED, BoardType.DIAMOND, 9, List.of());

        file.save(empty);

        assertEquals(empty, file.load());
    }

    @Test
    void savingReplacesTheEarlierRecording() throws IOException {
        RecordingFile file = file();
        GameRecording second = new GameRecording(GameMode.AUTOMATED, BoardType.HEXAGON, 5, List.of());

        file.save(RECORDING);
        file.save(second);

        assertEquals(second, file.load());
    }

    @Test
    void missingFileThrows() {
        assertThrows(IOException.class, () -> file().load());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "not a recording",
            "MODE MANUAL",
            "MODE SIDEWAYS\nBOARD ENGLISH 7",
            "MODE MANUAL\nBOARD SQUARE 7",
            "MODE MANUAL\nBOARD ENGLISH 8",
            "MODE MANUAL\nBOARD ENGLISH seven",
            "MODE MANUAL\nBOARD ENGLISH 7\nJUMP 1,3 3,3",
            "MODE MANUAL\nBOARD ENGLISH 7\nMOVE 1,3",
            "MODE MANUAL\nBOARD ENGLISH 7\nMOVE 1;3 3,3",
            "MODE MANUAL\nBOARD ENGLISH 7\nRANDOMIZE"
    })
    void damagedFileThrows(String contents) throws IOException {
        RecordingFile file = file();
        Files.writeString(file.getPath(), contents);

        assertThrows(IOException.class, () -> file.load());
    }
}