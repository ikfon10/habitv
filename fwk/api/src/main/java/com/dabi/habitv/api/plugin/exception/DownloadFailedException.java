package com.dabi.habitv.api.plugin.exception;

/** Business-level failure while downloading an episode (404, DNS, unsupported URL, ...). */
public class DownloadFailedException extends HabiTvBusinessException {

    private static final long serialVersionUID = -7917171517194292179L;

    public DownloadFailedException(final Exception exception) {
        super(exception.getMessage(), exception);
    }

    public DownloadFailedException(final String message) {
        super(message);
    }

    public DownloadFailedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
