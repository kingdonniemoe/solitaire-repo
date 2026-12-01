package solitaire.model;

import java.util.Objects;

/**
 * A peg jumped from one to another
 */
public final class MoveEvent implements GameEvent {

    private final Position from;
    private final Position to;

    public MoveEvent(Position from, Position to) {
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MoveEvent other)) {
            return false;
        }
        return from.equals(other.from) && to.equals(other.to);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }

    @Override
    public String toString() {
        return "Move from" + from + " to " + to;
    }
}