package solitaire.controller;

import java.io.IOException;
import java.util.List;

import solitaire.model.BoardType;
import solitaire.model.GameEvent;
import solitaire.model.GameMode;
import solitaire.recording.GameRecording;
import solitaire.recording.RecordingFile;

public class Recorder {
    private final RecordingFile file;
    private boolean recording;
    private GameMode mode;
    private BoardType type;
    private int size;

    public Recorder(RecordingFile file) {
        this.file = file;
    }

    public void start(GameMode mode, BoardType type, int size) {
        this.mode = mode;
        this.type = type;
        this.size = size;
        recording = true;
    }

    public void stop() {
        recording = false;
    }

    public boolean isRecording() {
        return recording;
    }

    public boolean save(List<GameEvent> history) {
        if (!recording) {
            return true;
        }
        try {
            file.save(new GameRecording(mode, type, size, history));
            return true;
        } catch (IOException e) {
            recording = false;
            return false;
        }
    }
}
