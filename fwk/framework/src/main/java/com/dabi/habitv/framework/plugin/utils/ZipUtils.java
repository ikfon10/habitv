package com.dabi.habitv.framework.plugin.utils;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Safe ZIP extractor. Rejects entries that attempt to escape the output folder (Zip Slip). */
public final class ZipUtils {

    private static final Logger LOG = LoggerFactory.getLogger(ZipUtils.class);
    private static final int BUFFER_SIZE = 8 * 1024;

    private ZipUtils() {}

    public static void unZipIt(final File zipFile, final String outputFolder) {
        final File folder = new File(outputFolder);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new TechnicalException(new IOException("Cannot create output folder: " + folder.getAbsolutePath()));
        }
        final File canonicalFolder;
        try {
            canonicalFolder = folder.getCanonicalFile();
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }

        final byte[] buffer = new byte[BUFFER_SIZE];
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry ze;
            while ((ze = zis.getNextEntry()) != null) {
                final File target = ensureInside(canonicalFolder, ze.getName());
                if (ze.isDirectory()) {
                    if (!target.exists() && !target.mkdirs()) {
                        throw new TechnicalException(
                                new IOException("Cannot create directory: " + target.getAbsolutePath()));
                    }
                    continue;
                }
                final File parent = target.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw new TechnicalException(
                            new IOException("Cannot create parent directory: " + parent.getAbsolutePath()));
                }
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
            }
            LOG.debug("Extracted {} to {}", zipFile, canonicalFolder);
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }

    /**
     * Resolve {@code entryName} relative to {@code baseDir} and verify the resulting canonical
     * path is still inside {@code baseDir}. Defends against malicious archives that use
     * {@code ../} to escape the target directory ("Zip Slip", CWE-22).
     */
    private static File ensureInside(final File baseDir, final String entryName) throws IOException {
        final File resolved = new File(baseDir, entryName).getCanonicalFile();
        final String basePath = baseDir.getCanonicalPath() + File.separator;
        if (!resolved.getCanonicalPath().startsWith(basePath) && !resolved.equals(baseDir)) {
            throw new IOException("Zip entry is outside the target directory: " + entryName);
        }
        return resolved;
    }
}
