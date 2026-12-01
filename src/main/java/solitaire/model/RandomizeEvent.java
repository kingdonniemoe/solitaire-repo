package solitaire.model;

import java.util.List;

/**
 * Randomized Board. Holds where pegs end up
 */
public final class RandomizeEvent implements GameEvent {
    private final List<Position> pegs;

    public RandomizeEvent(List<Position> pegs) {
        this.pegs = List.copyOf(pegs);
    }

    public List<Position> getPegs() {
        return pegs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RandomizeEvent other)) {
            return false;
        }
        return pegs.equals(other.pegs);
    }

    @Override
    public int hashCode() {
        return pegs.hashCode();
    }

    @Override
    public String toString() {
        return "Randomize to " + pegs;
    }

}