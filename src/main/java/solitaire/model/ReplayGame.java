package solitaire.model;

import java.util.List;

/**
 * Plays back a recorded game one event at a time
 */
public class ReplayGame extends SolitaireGame implements SelfPlaying {
    private final List<GameEvent> events;
    private int next;

    public ReplayGame(Board board, List<GameEvent> events) {
        super(board);
        this.events = events;
    }

    @Override
    public boolean hasNext() {
        return next < events.size();
    }

    @Override
    public boolean playNext() {
        if (!hasNext()) {
            return false;
        }

        GameEvent event = events.get(next);
        switch (event) {
            case MoveEvent move -> replayMove(move);
            case RandomizeEvent randomize -> replayRandomize(randomize);
            default -> throw new IllegalStateException("Unknown event type: " + event);
        }
        next++;
        return true;
    }

    private void replayMove(MoveEvent move) {
        if (!applyMove(move.getFrom(), move.getTo())) {
            throw new IllegalStateException("The recorded move isn't legal here: " + move);
        }
    }

    private void replayRandomize(RandomizeEvent randomize) {
        try {
            arrangePegs(randomize.getPegs());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("The recorded randomize doesn't fit this board", e);
        }
        recordRandomize();
    }
}