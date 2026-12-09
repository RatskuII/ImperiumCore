package dev.RatFjc.ImperiumCore.extras.configure;

/**
 * A builder. It builds stuff. Crazy right?
 * @param <R> What are we building today?
 */
public abstract class AbstractBuilder<R> {

    /**
     * Represents the output of this builder.
     * @return What have we built?
     */
    protected abstract R out();

    protected R out(Object argument) {
        return null;
    }
}
