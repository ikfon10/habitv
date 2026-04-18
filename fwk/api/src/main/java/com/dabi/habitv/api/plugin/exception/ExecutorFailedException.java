package com.dabi.habitv.api.plugin.exception;

/**
 * Subprocess finished with a non-zero exit code or emitted an error that
 * stops the retrieval/export pipeline. Technical flavour because it usually
 * points at a broken/misconfigured external tool (ffmpeg, yt-dlp, ...).
 *
 * <p>Logging used to happen in the constructor; callers now decide when and
 * how to log so that rethrow / wrap doesn't duplicate lines.</p>
 */
public class ExecutorFailedException extends HabiTvTechnicalException {

    private static final long serialVersionUID = -3244886187302237470L;

    private final String fullOuput;

    private final String lastLine;

    private final String cmd;

    public ExecutorFailedException(
            final String cmd, final String fullOuput, final String lastLine, final Throwable throwable) {
        super(lastLine, throwable);
        this.fullOuput = fullOuput;
        this.cmd = cmd;
        this.lastLine = lastLine;
    }

    public String getFullOuput() {
        return fullOuput;
    }

    public String getCmd() {
        return cmd;
    }

    public String getLastLine() {
        return lastLine;
    }
}
