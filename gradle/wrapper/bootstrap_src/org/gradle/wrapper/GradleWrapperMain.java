package org.gradle.wrapper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Minimal, Java-only, self-contained Gradle bootstrap for offline project packaging.
 * Downloads an official Gradle distribution URL from gradle-wrapper.properties on first use.
 * The official Gradle and Android plugins are then installed by Android Studio/Gradle.
 * This bootstrap is NOT the official Gradle Wrapper binary.
 */
public final class GradleWrapperMain {
    public static void main(String[] args) throws Exception {
        File project = new File(System.getProperty("user.dir")).getCanonicalFile();
        File propertiesFile = new File(project, "gradle/wrapper/gradle-wrapper.properties");
        if (!propertiesFile.exists()) throw new IllegalStateException("Missing: " + propertiesFile);
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(propertiesFile)) { p.load(in); }
        String distributionUrl = p.getProperty("distributionUrl");
        if (distributionUrl == null || !distributionUrl.startsWith("https://services.gradle.org/distributions/gradle-")) {
            throw new SecurityException("Unexpected Gradle download address.");
        }
        String zipName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String versionDir = zipName.replace("-bin.zip", "").replace("-all.zip", "");
        File cache = new File(System.getProperty("user.home"), ".gradle/campusguard/bootstrap");
        if (!cache.isDirectory() && !cache.mkdirs()) throw new IllegalStateException("Cannot create " + cache);
        File distributionDir = new File(cache, versionDir);
        File gradleHome = new File(distributionDir, versionDir);
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        File executable = new File(gradleHome, windows ? "bin/gradle.bat" : "bin/gradle");
        if (!executable.exists()) {
            System.out.println("Downloading official " + zipName + " from Gradle (first sync only)...");
            File download = new File(cache, zipName + ".partial");
            URL url = new URL(distributionUrl);
            try (InputStream in = url.openStream(); FileOutputStream out = new FileOutputStream(download)) {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            }
            File extracted = new File(cache, versionDir + "-unpacking");
            if (extracted.exists()) delete(extracted);
            if (!extracted.mkdirs()) throw new IllegalStateException("Cannot create " + extracted);
            Path safeRoot = extracted.getCanonicalFile().toPath();
            try (ZipInputStream zip = new ZipInputStream(new FileInputStream(download))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    Path dest = safeRoot.resolve(entry.getName()).normalize();
                    if (!dest.startsWith(safeRoot)) throw new SecurityException("Unsafe zip entry");
                    File target = dest.toFile();
                    if (entry.isDirectory()) {
                        if (!target.isDirectory() && !target.mkdirs()) throw new IllegalStateException("Cannot create " + target);
                    } else {
                        File dir = target.getParentFile();
                        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("Cannot create " + dir);
                        try (FileOutputStream out = new FileOutputStream(target)) {
                            byte[] buffer = new byte[65536];
                            int read;
                            while ((read = zip.read(buffer)) != -1) out.write(buffer, 0, read);
                        }
                    }
                    zip.closeEntry();
                }
            }
            if (distributionDir.exists()) delete(distributionDir);
            Files.move(extracted.toPath(), distributionDir.toPath());
            download.delete();
            executable.setExecutable(true);
        }
        ArrayList<String> cmd = new ArrayList<>();
        cmd.add(executable.getAbsolutePath());
        for (String s : args) cmd.add(s);
        ProcessBuilder builder = new ProcessBuilder(cmd).directory(project).inheritIO();
        int exitCode = builder.start().waitFor();
        System.exit(exitCode);
    }
    private static void delete(File file) throws Exception {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File c : children) delete(c);
        }
        Files.deleteIfExists(file.toPath());
    }
}
