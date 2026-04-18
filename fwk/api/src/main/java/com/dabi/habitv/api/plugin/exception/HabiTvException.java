package com.dabi.habitv.api.plugin.exception;

/**
 * Marker interface implemented by every habiTv-specific exception so UI and
 * test code can branch on the exception "flavour" without reflecting on the
 * concrete class.
 *
 * <p>Consumers typically match on {@link HabiTvBusinessException} versus
 * {@link HabiTvTechnicalException}; this interface exists so that checked
 * exceptions (such as {@link InvalidEpisodeException}) can still opt in.</p>
 */
public interface HabiTvException {
    /**
     * Short, UI-friendly message to surface to the user.
     * The default implementation returns the exception message; subclasses
     * (notably business exceptions) may override to localize.
     */
    default String getUserMessage() {
        return this instanceof Throwable t ? t.getMessage() : null;
    }
}
