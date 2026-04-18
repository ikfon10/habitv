package com.dabi.habitv.api.plugin.exception;

/**
 * The parsed episode metadata is incomplete or malformed.
 *
 * <p>Business-flavour error (checked) — implements {@link HabiTvException}
 * so UI layers can still type-switch on it.</p>
 */
public class InvalidEpisodeException extends Exception implements HabiTvException {

    private static final long serialVersionUID = 300707895096865066L;

    private final String errorField;

    private CauseField causeField;

    public enum CauseField {
        CATEGORY,
        NAME,
        URL;
    }

    public InvalidEpisodeException(final String errorField, final CauseField cause) {
        super("Invalid episode: " + cause + "=" + errorField);
        this.errorField = errorField;
        this.causeField = cause;
    }

    public String getErrorField() {
        return errorField;
    }

    public CauseField getCauseField() {
        return causeField;
    }

    public void setCause(final CauseField cause) {
        this.causeField = cause;
    }
}
