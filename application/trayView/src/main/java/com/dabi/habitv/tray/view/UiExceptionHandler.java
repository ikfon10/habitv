package com.dabi.habitv.tray.view;

import com.dabi.habitv.api.plugin.exception.ExecutorStoppedException;
import com.dabi.habitv.api.plugin.exception.HabiTvBusinessException;
import com.dabi.habitv.api.plugin.exception.HabiTvException;
import com.dabi.habitv.api.plugin.exception.HabiTvTechnicalException;
import com.dabi.habitv.utils.DirUtils;
import java.awt.Desktop;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Centralized uncaught-exception handler for the trayView JavaFX application.
 *
 * <p>Install once from the JavaFX {@code start(Stage)} method via
 * {@link #install()}. It maps {@link HabiTvException} flavours to
 * user-friendly dialogs:</p>
 * <ul>
 *   <li>{@link HabiTvBusinessException}: localized message + "OK" to dismiss.</li>
 *   <li>{@link HabiTvTechnicalException} (and anything unexpected): generic
 *       "internal error" dialog with an expandable stack trace and an
 *       "Open log" button that reveals the Logback rotating file.</li>
 *   <li>{@link ExecutorStoppedException}: silent (not an error).</li>
 * </ul>
 */
public final class UiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(UiExceptionHandler.class);

    private UiExceptionHandler() {}

    /** Register this handler as the default uncaught-exception handler for every thread. */
    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> handle(throwable));
    }

    /** Surface the given throwable to the user (safe to call from any thread). */
    public static void handle(final Throwable throwable) {
        if (throwable == null || throwable instanceof ExecutorStoppedException) {
            return;
        }
        LOG.error("Unhandled exception reaching UI", throwable);
        Platform.runLater(() -> showAlert(throwable));
    }

    private static void showAlert(final Throwable throwable) {
        final boolean business = throwable instanceof HabiTvBusinessException;
        final Alert alert = new Alert(business ? AlertType.WARNING : AlertType.ERROR);
        alert.setTitle(business ? "habiTv - Information" : "habiTv - Erreur interne");
        alert.setHeaderText(business ? "Action impossible" : "Une erreur interne est survenue");
        alert.setContentText(
                business
                        ? safeMessage(throwable)
                        : "Détails dans le fichier de log. Cliquez sur \"Afficher\" pour le localiser.");

        alert.getDialogPane().setExpandableContent(buildDetailsPane(throwable));

        if (!business) {
            final ButtonType openLog = new ButtonType("Ouvrir le dossier du log");
            alert.getButtonTypes().add(openLog);
            alert.showAndWait().filter(openLog::equals).ifPresent(b -> revealLogFolder());
        } else {
            alert.showAndWait();
        }
    }

    private static GridPane buildDetailsPane(final Throwable throwable) {
        final StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        final TextArea textArea = new TextArea(sw.toString());
        textArea.setEditable(false);
        textArea.setWrapText(false);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);
        final GridPane expContent = new GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(new Label("Trace complète :"), 0, 0);
        expContent.add(textArea, 0, 1);
        return expContent;
    }

    private static String safeMessage(final Throwable throwable) {
        if (throwable instanceof HabiTvException he) {
            final String msg = he.getUserMessage();
            if (msg != null && !msg.isBlank()) {
                return msg;
            }
        }
        final String msg = throwable.getMessage();
        return msg == null || msg.isBlank() ? throwable.getClass().getSimpleName() : msg;
    }

    private static void revealLogFolder() {
        try {
            final File logFile = new File(DirUtils.getLogFileSlash());
            final File folder = logFile.getParentFile();
            if (folder != null && folder.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(folder);
            }
        } catch (final Exception e) {
            LOG.warn("Could not open log folder", e);
        }
    }
}
