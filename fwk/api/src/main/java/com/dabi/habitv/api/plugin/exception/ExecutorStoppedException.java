package com.dabi.habitv.api.plugin.exception;

/**
 * Control-flow signal that a subprocess was intentionally stopped by the user
 * or a shutdown hook.
 *
 * <p>Not a "real" error; UI layers must not treat it as a failure (no dialog,
 * no stack trace shown). It is still unchecked for ergonomic propagation
 * through blocking APIs.</p>
 */
public class ExecutorStoppedException extends RuntimeException implements HabiTvException {

    private static final long serialVersionUID = -3244886187302237470L;

    private final String cmd;

    public ExecutorStoppedException(final String cmd) {
        super("Command stopped");
        this.cmd = cmd;
    }

    public String getCmd() {
        return cmd;
    }
}
