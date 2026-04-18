package com.dabi.habitv.framework.plugin.utils;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtils {

    public static void unZipIt(File zipFile, String outputFolder) {

        byte[] buffer = new byte[1024];

        try {

            // create output directory is not exists
            File folder = new File(outputFolder);
            if (!folder.exists()) {
                folder.mkdir();
            }

            final String canonicalOutputFolder = folder.getCanonicalPath() + File.separator;

            // get the zip file content
            ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile));
            // get the zipped file list entry
            ZipEntry ze = zis.getNextEntry();

            while (ze != null) {

                String fileName = ze.getName();
                File newFile = new File(outputFolder + File.separator + fileName);

                // Prevent Zip Slip: verify entry resolves inside the output directory
                if (!newFile.getCanonicalPath().startsWith(canonicalOutputFolder)) {
                    zis.closeEntry();
                    zis.close();
                    throw new TechnicalException(
                            new IllegalStateException("Zip entry is outside of the target directory: " + fileName));
                }

                // create all non exists folders
                // else you will hit FileNotFoundException for compressed folder
                new File(newFile.getParent()).mkdirs();

                FileOutputStream fos = new FileOutputStream(newFile);

                int len;
                while ((len = zis.read(buffer)) > 0) {
                    fos.write(buffer, 0, len);
                }

                fos.close();
                ze = zis.getNextEntry();
            }

            zis.closeEntry();
            zis.close();

        } catch (IOException ex) {
            throw new TechnicalException(ex);
        }
    }
}
