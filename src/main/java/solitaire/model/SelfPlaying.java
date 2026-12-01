package solitaire.model;

/**
 * A game that moves on its own, one step at a time
 */
public interface SelfPlaying {
    boolean hasNext();

    boolean playNext();
}