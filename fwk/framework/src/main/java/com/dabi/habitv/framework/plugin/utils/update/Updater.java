package com.dabi.habitv.framework.plugin.utils.update;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.dabi.habitv.framework.plugin.utils.AlphanumComparator;
import com.dabi.habitv.framework.plugin.utils.update.FindArtifactUtils.ArtifactVersion;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Updater {

    private static final Logger LOG = LoggerFactory.getLogger(Updater.class);

    /** Artifact/file names accepted for update: letters, digits, dash, dot, underscore. */
    private static final java.util.regex.Pattern SAFE_NAME = java.util.regex.Pattern.compile("[A-Za-z0-9._-]+");

    private final String folderToUpdate;

    private final String groupId;

    private final String coreVersion;

    private final boolean autoriseSnapshot;

    public Updater(
            final String folderToUpdate,
            final String groupId,
            final String coreVersion,
            final boolean autoriseSnapshot) {
        this.folderToUpdate = folderToUpdate;
        this.groupId = groupId;
        this.coreVersion = coreVersion;
        this.autoriseSnapshot = autoriseSnapshot;
    }

    public void update(final String... filesToUpdate) {
        final File currentFolder = resolveFolder();
        if (!currentFolder.exists()) {
            if (!currentFolder.mkdirs()) {
                throw new TechnicalException(
                        new IOException("Cannot create update folder: " + currentFolder.getAbsolutePath()));
            }
        } else if (deleteFiles()) {
            final List<String> filesToUpdateList = Arrays.asList(filesToUpdate);
            final File[] folderFiles = currentFolder.listFiles();
            if (folderFiles != null) {
                for (final File folderFile : folderFiles) {
                    if (!filesToUpdateList.contains(folderFile.getName().replace("." + getLocalExtension(), ""))) {
                        if (!folderFile.delete()) {
                            LOG.warn("Could not delete stale file {}", folderFile.getAbsolutePath());
                        }
                    }
                }
            }
        }

        for (final String fileToUpdate : filesToUpdate) {
            try {
                updateFile(currentFolder, fileToUpdate);
            } catch (final Exception e) {
                LOG.error("Failed to update {}", fileToUpdate, e);
            }
        }
    }

    protected abstract boolean deleteFiles();

    private void updateFile(final File currentFolder, final String fileToUpdate) {
        validateArtifactName(fileToUpdate);
        onChecking(fileToUpdate);
        final ArtifactVersion artifactNewVersion = FindArtifactUtils.findLastVersionUrl(
                groupId, fileToUpdate, coreVersion, autoriseSnapshot, getServerExtension());
        if (artifactNewVersion == null) {
            LOG.info("Nothing found for {}", fileToUpdate);
            return;
        }
        final File currentFile = resolveInsideFolder(currentFolder, fileToUpdate + "." + getLocalExtension());
        if (currentFile.exists()) {
            final String currentVersion = getCurrentVersion(currentFile);
            if (currentVersion == null
                    || currentVersion.contains("-SNAPSHOT")
                    || AlphanumComparator.INSTANCE.compare(currentVersion, artifactNewVersion.getVersion()) < 0) {
                updateFile(artifactNewVersion, currentFile);
            }
        } else {
            updateFile(artifactNewVersion, currentFile);
        }
    }

    protected abstract void onChecking(String fileToUpdate);

    protected abstract String getCurrentVersion(File currentFile);

    protected abstract String getLocalExtension();

    protected abstract String getServerExtension();

    private void updateFile(final ArtifactVersion artifactNewVersion, final File current) {
        if (performUpdate(current, artifactNewVersion)) {
            onUpdate(current, artifactNewVersion);
            final File newVersion;
            try {
                newVersion = new File(downloadFile(artifactNewVersion.getUrl(), current.getPath() + ".tmp"));
            } catch (final IOException e) {
                onUpdateError(current, artifactNewVersion);
                throw new TechnicalException(e);
            }
            try {
                verifyDownloadedChecksum(newVersion, artifactNewVersion.getSha256());
            } catch (final TechnicalException e) {
                deleteQuietly(newVersion.toPath());
                onUpdateError(current, artifactNewVersion);
                throw e;
            }
            updateFile(current, newVersion);

            onUpdateDone(current, artifactNewVersion);
        }
    }

    private static void deleteQuietly(final Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (final IOException e) {
            LOG.warn("Could not delete {}", path, e);
        }
    }

    /**
     * When the update manifest supplies {@code expectedHex}, the downloaded file must match before it replaces
     * the current artifact.
     */
    private static void verifyDownloadedChecksum(final File downloaded, final String expectedHex) {
        if (expectedHex == null || expectedHex.isBlank()) {
            return;
        }
        final String actual = FileChecksumUtils.sha256Hex(downloaded);
        if (!actual.equalsIgnoreCase(expectedHex.trim())) {
            throw new TechnicalException(
                    "SHA-256 mismatch for downloaded update (expected " + expectedHex + ", got " + actual + ")");
        }
    }

    protected abstract void onUpdateError(File current, ArtifactVersion artifactNewVersion);

    protected abstract void onUpdateDone(File current, ArtifactVersion artifactNewVersion);

    protected abstract void onUpdate(File current, ArtifactVersion artifactNewVersion);

    protected abstract boolean performUpdate(File current, ArtifactVersion artifactNewVersion);

    protected void updateFile(final File current, final File newVersion) {
        if (!newVersion.exists()) {
            return;
        }
        final File folder = resolveFolder();
        final File safeCurrent = ensureInside(folder, current);
        final File safeNewVersion = ensureInside(folder, newVersion);
        if (safeCurrent.exists()) {
            try {
                Files.delete(safeCurrent.toPath());
            } catch (final IOException e) {
                throw new TechnicalException(e);
            }
        }
        if (!safeNewVersion.renameTo(safeCurrent)) {
            throw new TechnicalException(new IOException(
                    "Cannot rename " + safeNewVersion.getAbsolutePath() + " to " + safeCurrent.getAbsolutePath()));
        }
    }

    /** Accept only {@code https} or {@code file} URLs; reject anything attacker-controlled. */
    private String downloadFile(final String filePath, final String destination) throws IOException {
        final URI uri;
        try {
            uri = new URI(filePath);
        } catch (final URISyntaxException e) {
            throw new IOException("Invalid artifact URL: " + filePath, e);
        }
        final String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!"https".equals(scheme) && !"file".equals(scheme)) {
            throw new IOException("Unsupported artifact URL scheme: " + scheme);
        }
        final File folder = resolveFolder();
        final File safeDestination = ensureInside(folder, new File(destination));
        final URL website = uri.toURL();
        try (ReadableByteChannel rbc = Channels.newChannel(website.openStream());
                FileOutputStream fos = new FileOutputStream(safeDestination)) {
            fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
            return safeDestination.getAbsolutePath();
        }
    }

    public String getFolderToUpdate() {
        return folderToUpdate;
    }

    /** Resolve the configured update folder to an absolute, canonical File. */
    private File resolveFolder() {
        try {
            return new File(folderToUpdate).getCanonicalFile();
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }

    private static void validateArtifactName(final String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches()) {
            throw new TechnicalException("Refusing unsafe artifact name: " + name);
        }
    }

    private static File resolveInsideFolder(final File baseFolder, final String relativeName) {
        return ensureInside(baseFolder, new File(baseFolder, relativeName));
    }

    /**
     * Ensure the target {@link File} resolves inside {@code baseFolder}. Defends the caller
     * against path-traversal (CWE-22) on fields that may be attacker-influenced.
     */
    public static File ensureInside(final File baseFolder, final File candidate) {
        try {
            final File canonicalBase = baseFolder.getCanonicalFile();
            final File canonicalCandidate = candidate.getCanonicalFile();
            final String basePath = canonicalBase.getPath() + File.separator;
            if (!canonicalCandidate.getPath().equals(canonicalBase.getPath())
                    && !canonicalCandidate.getPath().startsWith(basePath)) {
                throw new TechnicalException("Refusing path outside update folder: " + candidate);
            }
            return canonicalCandidate;
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }
}
