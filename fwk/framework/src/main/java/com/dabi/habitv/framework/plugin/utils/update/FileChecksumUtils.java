package com.dabi.habitv.framework.plugin.utils.update;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** SHA-256 helpers for downloaded update artifacts. */
public final class FileChecksumUtils {

    private FileChecksumUtils() {}

    /**
     * Computes the SHA-256 digest of {@code file} as lowercase hexadecimal (64 chars).
     */
    public static String sha256Hex(final File file) {
        try {
            final MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream in = new BufferedInputStream(new FileInputStream(file));
                    DigestInputStream din = new DigestInputStream(in, md)) {
                final byte[] buf = new byte[8192];
                while (din.read(buf) != -1) {
                    // digest updated by DigestInputStream
                }
            }
            return toHex(md.digest());
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new TechnicalException(e);
        }
    }

    private static String toHex(final byte[] digest) {
        final StringBuilder sb = new StringBuilder(digest.length * 2);
        for (final byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
