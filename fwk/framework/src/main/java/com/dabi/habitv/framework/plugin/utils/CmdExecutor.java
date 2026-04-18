package com.dabi.habitv.framework.plugin.utils;

import com.dabi.habitv.api.plugin.exception.ExecutorFailedException;
import com.dabi.habitv.api.plugin.exception.ExecutorStoppedException;
import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.dabi.habitv.api.plugin.holder.ProcessHolder;
import com.dabi.habitv.framework.FrameworkConf;
import com.dabi.habitv.framework.concurrent.HabitvExecutors;
import com.dabi.habitv.framework.plugin.exception.HungProcessException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs external commands safely and reports progression.
 *
 * <p>Subprocesses are launched via {@link ProcessBuilder} with a
 * {@code List<String>} argv, never a shell-parsed string. When the optional
 * {@code cmdProcessor} is provided, its tokens are treated as a fixed prefix
 * and any occurrence of {@code #CMD#} is substituted with the raw command
 * string. Otherwise, the command is tokenized by {@link CommandLineTokenizer}.</p>
 *
 * <p>On {@link #stop()} the child is asked to terminate and is force-killed
 * with {@link Process#destroyForcibly()} if it does not exit within the
 * grace period.</p>
 */
public class CmdExecutor implements ProcessHolder {

    private static final Logger LOG = LoggerFactory.getLogger(CmdExecutor.class);

    protected static final int PERCENTAGE = 100;

    private static final String CMD_TOKEN = "#CMD#";

    /** Grace period (seconds) between {@code destroy} and {@code destroyForcibly}. */
    private static final long FORCIBLE_KILL_GRACE_SECONDS = 5L;

    private String fullOutput = null;

    private final String cmdProcessor;

    private final long maxHungTime;

    private volatile boolean hungThread;

    private volatile boolean ended = false;

    private Process process;
    private volatile boolean stopped = false;
    private final String cmd;
    private String lastOutputLine = null;
    private String progression;

    private Thread killThread;

    /** Captures the first I/O exception thrown in a worker thread so start() can rethrow it. */
    private final AtomicReference<Throwable> workerException = new AtomicReference<>();

    public CmdExecutor(final String cmdProcessor, final String cmd, final long maxHungTime) {
        super();
        this.cmd = cmd;
        this.cmdProcessor = cmdProcessor;
        this.maxHungTime = maxHungTime;
        this.hungThread = false;
    }

    @Override
    public void stop() {
        stopped = true;
        ended = true;
        if (process != null) {
            terminateProcess(process);
            ProcessingThreads.removeProcessing(process);
        }
    }

    public String getProgression() {
        return progression;
    }

    public void start() {
        init();
        final StringBuffer fullOutput = new StringBuffer();

        try {
            process = buildProcess();

            ProcessingThreads.addProcessing(process);
            final Thread outputThread = treatCmdOutput(process.getInputStream(), fullOutput);
            outputThread.start();

            final Thread errorThread = treatCmdOutput(process.getErrorStream(), fullOutput);
            errorThread.start();

            if (getHungProcessTime() != -1) {
                killThread = buildKillerThread(fullOutput, process);
                killThread.start();
            }
            errorThread.join();
            outputThread.join();
            ended = true;
            final Throwable workerThrowable = workerException.get();
            if (workerThrowable != null) {
                terminateProcess(process);
                throw new TechnicalException(workerThrowable);
            }
            if (hungThread) {
                terminateProcess(process);
                throw new HungProcessException(cmd, fullOutput.toString(), lastOutputLine, maxHungTime);
            } else {
                process.waitFor();
            }
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExecutorFailedException(cmd, fullOutput.toString(), lastOutputLine, e);
        } finally {
            if (process != null) {
                ProcessingThreads.removeProcessing(process);
            }
        }

        if (stopped) {
            throw new ExecutorStoppedException(cmd);
        }

        if (process.exitValue() != 0 || (getLastOutputLine() != null && !isSuccess(fullOutput.toString()))) {
            throw new ExecutorFailedException(cmd, fullOutput.toString(), lastOutputLine, null);
        }
        this.fullOutput = fullOutput.toString();
    }

    private void init() {
        fullOutput = null;
        hungThread = false;
        ended = false;
        process = null;
        stopped = false;
        lastOutputLine = null;
        progression = null;
        workerException.set(null);
    }

    private Thread buildKillerThread(final StringBuffer fullOutput, final Process process) {
        return HabitvExecutors.newThread(
                () -> {
                    String oldOutput = fullOutput.toString();
                    while (!hungThread && !ended) {
                        try {
                            Thread.sleep(getHungProcessTime());
                        } catch (final InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new TechnicalException(e);
                        }
                        final String newOutput = fullOutput.toString();
                        if (oldOutput != null && oldOutput.equals(newOutput)) {
                            hungThread = true;
                            terminateProcess(process);
                        } else {
                            oldOutput = newOutput;
                        }
                    }
                },
                "CmdExecutor-Killer-" + safeThreadName(cmd),
                true);
    }

    protected long getHungProcessTime() {
        return -1;
    }

    /**
     * Build the child process using {@link ProcessBuilder}.
     * <p>Subclasses can override for custom launching logic, but must never
     * fall back to a shell-parsed command string.</p>
     */
    protected Process buildProcess() throws ExecutorFailedException {
        final List<String> args = buildArgv();
        if (LOG.isDebugEnabled()) {
            LOG.debug("exec: {}", args);
        }
        try {
            return new ProcessBuilder(args).start();
        } catch (final IOException e) {
            throw new ExecutorFailedException(cmd, e.getMessage(), e.getMessage(), e);
        }
    }

    private List<String> buildArgv() {
        if (cmdProcessor == null || cmdProcessor.isEmpty()) {
            return CommandLineTokenizer.tokenize(cmd);
        }
        final List<String> processorTokens = CommandLineTokenizer.tokenize(cmdProcessor);
        final List<String> result = new ArrayList<>(processorTokens.size());
        for (final String token : processorTokens) {
            if (token.contains(CMD_TOKEN)) {
                result.add(token.replace(CMD_TOKEN, cmd));
            } else {
                result.add(token);
            }
        }
        return result;
    }

    private Thread treatCmdOutput(final InputStream inputStream, final StringBuffer fullOutput) {
        return HabitvExecutors.newThread(
                () -> {
                    try (BufferedReader reader =
                            new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                        String line;
                        long lastTime = 0;
                        while ((line = reader.readLine()) != null && !hungThread) {
                            fullOutput.append(line);
                            fullOutput.append('\n');
                            lastOutputLine = line;
                            final String lastHandledLine = progression;
                            final String newProgression = handleProgression(line);
                            if (newProgression != null) {
                                progression = newProgression;
                                LOG.debug("{}", line);
                                final long now = System.currentTimeMillis();
                                if (progression != null && (now - lastTime) > FrameworkConf.TIME_BETWEEN_LOG) {
                                    hungThread =
                                            isHungProcess(lastHandledLine, progression, now, lastTime, maxHungTime);
                                    lastTime = now;
                                }
                            }
                        }
                    } catch (final IOException ioe) {
                        workerException.compareAndSet(null, ioe);
                    }
                },
                "CmdExecutor-Out-" + safeThreadName(cmd),
                true);
    }

    private boolean isHungProcess(
            final String lastHandledLine,
            final String currentHandledLine,
            final long now,
            final long lastTime,
            final long maxHungTime) {
        if (LOG.isDebugEnabled()) {
            LOG.debug(
                    "lastHandledLine={} currentHandledLine={} now={} lastTime={} maxHungTime={}",
                    lastHandledLine,
                    currentHandledLine,
                    now,
                    lastTime,
                    maxHungTime);
        }
        return lastHandledLine != null
                && currentHandledLine != null
                && currentHandledLine.equals(lastHandledLine)
                && (now - lastTime) > maxHungTime;
    }

    /**
     * Terminate the child process gracefully, escalating to
     * {@link Process#destroyForcibly()} after a short grace period.
     */
    private static void terminateProcess(final Process process) {
        if (process == null || !process.isAlive()) {
            return;
        }
        process.destroy();
        try {
            if (!process.waitFor(FORCIBLE_KILL_GRACE_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
        }
    }

    private static String safeThreadName(final String cmd) {
        if (cmd == null) {
            return "<noop>";
        }
        final int end = Math.min(cmd.length(), 40);
        return cmd.substring(0, end).replaceAll("\\s+", "_");
    }

    protected String getLastOutputLine() {
        return lastOutputLine;
    }

    protected boolean isSuccess(final String fullOutput) {
        return true;
    }

    protected String handleProgression(final String line) {
        return null;
    }

    public String getFullOutput() {
        return fullOutput;
    }
}
