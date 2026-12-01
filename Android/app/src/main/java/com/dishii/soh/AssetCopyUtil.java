package com.dishii.soh;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class AssetCopyUtil {

    /** Receives the running count of asset files copied so the UI can show progress. */
    public interface ProgressListener {
        void onFilesCopied(int totalCopied);
    }

    private static final int ASSET_COPY_BUFFER_SIZE = 64 * 1024;
    private static final int PROGRESS_REPORT_INTERVAL = 100;

    public static void copyAssetsToExternal(Context context, String assetsFolderPath, String externalFolderPath) throws IOException {
        copyAssetsToExternal(context, assetsFolderPath, externalFolderPath, null);
    }

    public static void copyAssetsToExternal(Context context, String assetsFolderPath, String externalFolderPath,
                                            ProgressListener listener) throws IOException {
        int[] counter = new int[1];
        copyAssetsRecursive(context.getAssets(), assetsFolderPath, externalFolderPath, listener, counter);
        if (listener != null) {
            listener.onFilesCopied(counter[0]);
        }
    }

    private static void copyAssetsRecursive(AssetManager assetManager, String assetsFolderPath,
                                            String externalFolderPath, ProgressListener listener,
                                            int[] counter) throws IOException {
        String[] assetFiles = assetManager.list(assetsFolderPath);
        if (assetFiles == null) {
            // AssetManager.list() returns null on I/O error rather than throwing.
            throw new IOException("Failed to list assets: " + assetsFolderPath);
        }

        for (String assetFile : assetFiles) {
            String assetPath = assetsFolderPath + File.separator + assetFile;
            String externalPath = externalFolderPath + File.separator + assetFile;
            File externalFile = new File(externalPath);

            // AssetManager.list() is slow, and the bundle has thousands of files. Names with an
            // extension are almost always files, so try to open them directly and only fall back
            // to list() when open() reports the entry is not a file (i.e. it is a directory).
            if (assetFile.indexOf('.') > 0) {
                if (externalFile.isFile()) {
                    continue;
                }
                if (!externalFile.isDirectory() && copyAssetFile(assetManager, assetPath, externalFile)) {
                    counter[0]++;
                    if (listener != null && counter[0] % PROGRESS_REPORT_INTERVAL == 0) {
                        listener.onFilesCopied(counter[0]);
                    }
                    continue;
                }
            }

            String[] children = assetManager.list(assetPath);
            if (children == null) {
                throw new IOException("Failed to list assets: " + assetPath);
            }
            if (children.length > 0) {
                // It's a directory
                if (!externalFile.exists() && !externalFile.mkdirs()) {
                    throw new IOException("Failed to create asset directory: " + externalFile.getAbsolutePath());
                }
                copyAssetsRecursive(assetManager, assetPath, externalPath, listener, counter);
            } else if (!externalFile.exists()) {
                if (!copyAssetFile(assetManager, assetPath, externalFile)) {
                    // Cannot be opened as a file and has no children: an empty directory.
                    if (!externalFile.mkdirs()) {
                        throw new IOException("Failed to create asset directory: " + externalFile.getAbsolutePath());
                    }
                    continue;
                }
                counter[0]++;
                if (listener != null && counter[0] % PROGRESS_REPORT_INTERVAL == 0) {
                    listener.onFilesCopied(counter[0]);
                }
            }
        }
    }

    /**
     * Copies one asset file.
     *
     * @return false if {@code assetPath} cannot be opened as a file (for example it is a directory).
     */
    private static boolean copyAssetFile(AssetManager assetManager, String assetPath, File dest) throws IOException {
        InputStream in;
        try {
            in = assetManager.open(assetPath);
        } catch (java.io.FileNotFoundException e) {
            return false;
        }

        try {
            File parentDir = dest.getParentFile();
            if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
                throw new IOException("Failed to create asset parent directory: " + parentDir.getAbsolutePath());
            }
            try (OutputStream out = new FileOutputStream(dest)) {
                byte[] buffer = new byte[ASSET_COPY_BUFFER_SIZE];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
        } catch (IOException e) {
            // Do not leave a truncated file that the exists() check would later treat as complete.
            dest.delete();
            throw e;
        } finally {
            in.close();
        }
        return true;
    }

    public static void copyDirectory(File sourceDir, File targetDir) throws IOException {
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw new IOException("Failed to create target directory: " + targetDir.getAbsolutePath());
        }
        File[] files = sourceDir.listFiles();
        if (files == null) {
            throw new IOException("Failed to list source directory: " + sourceDir.getAbsolutePath());
        }
        for (File file : files) {
            File dest = new File(targetDir, file.getName());
            if (file.isDirectory()) {
                copyDirectory(file, dest);
            } else {
                copyFile(file, dest);
            }
        }
    }

    public static void copyDirectoryNoOverwrite(File sourceDir, File targetDir) throws IOException {
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw new IOException("Failed to create target directory: " + targetDir.getAbsolutePath());
        }
        File[] files = sourceDir.listFiles();
        if (files == null) {
            throw new IOException("Failed to list source directory: " + sourceDir.getAbsolutePath());
        }
        for (File file : files) {
            File dest = new File(targetDir, file.getName());
            if (file.isDirectory()) {
                copyDirectoryNoOverwrite(file, dest);
            } else {
                copyFileNoOverwrite(file, dest);
            }
        }
    }

    public static void copyDirectoryContentsNoOverwrite(File sourceDir, File targetDir) throws IOException {
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw new IOException("Failed to create target directory: " + targetDir.getAbsolutePath());
        }

        File[] files = sourceDir.listFiles();
        if (files == null) {
            throw new IOException("Failed to list source directory: " + sourceDir.getAbsolutePath());
        }

        for (File file : files) {
            File dest = new File(targetDir, file.getName());
            if (file.isDirectory()) {
                copyDirectoryNoOverwrite(file, dest);
            } else {
                copyFileNoOverwrite(file, dest);
            }
        }
    }

    public static void copyFile(File source, File dest) throws IOException {
        File parentDir = dest.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IOException("Failed to create target parent directory: " + parentDir.getAbsolutePath());
        }

        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[64*1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        } catch (IOException e) {
            dest.delete();
            throw e;
        }
    }

    public static void copyFileNoOverwrite(File source, File dest) throws IOException {
        if (dest.exists()) {
            return;
        }

        copyFile(source, dest);
    }
}
