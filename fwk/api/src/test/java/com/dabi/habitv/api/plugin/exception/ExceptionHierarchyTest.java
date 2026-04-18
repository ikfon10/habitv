package com.dabi.habitv.api.plugin.exception;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pins the invariants required by {@code UiExceptionHandler} and the plan (§2.3). */
public class ExceptionHierarchyTest {

    @Test
    public void technicalException_is_technical() {
        final Object e = new TechnicalException("boom");
        assertTrue(e instanceof HabiTvTechnicalException);
        assertTrue(e instanceof HabiTvException);
        assertFalse(e instanceof HabiTvBusinessException);
    }

    @Test
    public void downloadFailed_is_business() {
        final Object e = new DownloadFailedException("404");
        assertTrue(e instanceof HabiTvBusinessException);
        assertTrue(e instanceof HabiTvException);
        assertFalse(e instanceof HabiTvTechnicalException);
    }

    @Test
    public void executorFailed_is_technical() {
        final Object e = new ExecutorFailedException("cmd", "out", "last", null);
        assertTrue(e instanceof HabiTvTechnicalException);
        assertFalse(e instanceof HabiTvBusinessException);
    }

    @Test
    public void exportFailed_is_technical() {
        final Object e = new ExportFailedException(new RuntimeException("x"));
        assertTrue(e instanceof HabiTvTechnicalException);
        assertTrue(e instanceof ExecutorFailedException);
    }

    @Test
    public void executorStopped_is_habitvException_but_neither_flavour() {
        final Object e = new ExecutorStoppedException("ls");
        assertTrue(e instanceof HabiTvException);
        assertFalse(e instanceof HabiTvBusinessException);
        assertFalse(e instanceof HabiTvTechnicalException);
    }

    @Test
    public void invalidEpisode_is_habitvException() {
        final Object e = new InvalidEpisodeException("foo", InvalidEpisodeException.CauseField.URL);
        assertTrue(e instanceof HabiTvException);
    }
}
