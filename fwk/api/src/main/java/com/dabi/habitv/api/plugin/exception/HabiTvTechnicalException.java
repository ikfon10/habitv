package com.dabi.habitv.api.plugin.exception;

/**
 * Infrastructure / bug / impossible-state error: the operation failed for
 * reasons the user cannot act on directly.
 *
 * <p>UI layers should surface a generic "internal error" message and link
 * the user to the log file (see {@code DirUtils.getLogFileSlash()}).</p>
 */
public abstract class HabiTvTechnicalException extends RuntimeException implements HabiTvException {

    private static final long serialVersionUID = 1L;

    protected HabiTvTechnicalException(final String message) {
        super(message);
    }

    protected HabiTvTechnicalException(final String message, final Throwable cause) {
        super(message, cause);
    }

    protected HabiTvTechnicalException(final Throwable cause) {
        super(cause);
    }
}
