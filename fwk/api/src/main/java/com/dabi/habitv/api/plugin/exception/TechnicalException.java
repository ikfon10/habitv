package com.dabi.habitv.api.plugin.exception;

/**
 * Generic technical failure used throughout habiTv for wrapping checked
 * {@link java.io.IOException}, JAXB, and other infrastructure problems.
 *
 * <p>Concrete subclass of {@link HabiTvTechnicalException}; kept as a concrete
 * type because legacy call-sites instantiate it directly.</p>
 */
public class TechnicalException extends HabiTvTechnicalException {

    private static final long serialVersionUID = -6072107997453620547L;

    public TechnicalException(final Throwable e) {
        super(e);
    }

    public TechnicalException(final String message) {
        super(message);
    }

    public TechnicalException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
