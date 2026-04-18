package com.dabi.habitv.api.plugin.exception;

/**
 * User-recoverable error: bad URL, missing API key, site returned 4xx, etc.
 *
 * <p>UI layers should surface the message (in the user's language when
 * possible) and typically prompt the user to fix the configuration. Not a
 * sign of a bug in habiTv.</p>
 */
public abstract class HabiTvBusinessException extends RuntimeException implements HabiTvException {

    private static final long serialVersionUID = 1L;

    protected HabiTvBusinessException(final String message) {
        super(message);
    }

    protected HabiTvBusinessException(final String message, final Throwable cause) {
        super(message, cause);
    }

    protected HabiTvBusinessException(final Throwable cause) {
        super(cause);
    }
}
