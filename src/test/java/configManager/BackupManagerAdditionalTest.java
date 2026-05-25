package configManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class BackupManagerAdditionalTest {

    @TempDir
    private Path tempDir;

    @Test
    public void copyFolderRecursivelyCopiesFileContents() throws IOException {
        final Path src = tempDir.resolve("src");
        Files.createDirectories(src);
        final Path file = src.resolve("file.txt");
        Files.write(file, "data".getBytes(StandardCharsets.UTF_8));

        final Path dest = tempDir.resolve("dest");
        BackupManager.copyFolderRecursively(src.toFile(), dest.toFile());

        final Path copied = dest.resolve("file.txt");
        assertTrue(Files.exists(copied));
        assertEquals("data", new String(Files.readAllBytes(copied), StandardCharsets.UTF_8));
    }

    @Test
    public void copyFolderRecursivelyCopiesNestedDirectories() throws IOException {
        final Path src = tempDir.resolve("src_nested");
        final Path nested = src.resolve("child");
        Files.createDirectories(nested);
        Files.write(nested.resolve("child.txt"), "nested".getBytes(StandardCharsets.UTF_8));

        final Path dest = tempDir.resolve("dest_nested");
        BackupManager.copyFolderRecursively(src.toFile(), dest.toFile());

        assertTrue(Files.exists(dest.resolve("child").resolve("child.txt")));
    }

    @Test
    public void deleteFolderRecursivelyRemovesAll() throws IOException {
        final Path dir = tempDir.resolve("delete_me");
        Files.createDirectories(dir.resolve("sub"));
        Files.write(dir.resolve("sub").resolve("file.txt"), "x".getBytes(StandardCharsets.UTF_8));

        BackupManager.deleteFolderRecursively(dir.toFile());
        assertFalse(Files.exists(dir));
    }

    @Test
    public void removeOldBackupsDeletesOnlyBak() throws IOException {
        final Path root = tempDir.resolve("root");
        final Path keep = root.resolve("keep");
        final Path backup = root.resolve("remove.bak");
        Files.createDirectories(keep);
        Files.createDirectories(backup);
        Files.write(backup.resolve("file.txt"), "bak".getBytes(StandardCharsets.UTF_8));

        BackupManager.removeOldBackups(root.toFile());

        assertTrue(Files.exists(keep));
        assertFalse(Files.exists(backup));
    }

    @Test
    public void makeNewBackupCreatesBackupDir() throws IOException {
        final Path src = tempDir.resolve("account");
        Files.createDirectories(src);
        Files.write(src.resolve("config.txt"), "cfg".getBytes(StandardCharsets.UTF_8));

        BackupManager.makeNewBackup(src.toFile());

        final Path backup = tempDir.resolve("account.bak");
        assertTrue(Files.exists(backup));
        assertTrue(Files.exists(backup.resolve("config.txt")));
    }

    @Test
    public void copyFolderRecursivelyCreatesDestinationDir() throws IOException {
        final Path src = tempDir.resolve("src2");
        Files.createDirectories(src);
        Files.write(src.resolve("file.txt"), "data".getBytes(StandardCharsets.UTF_8));

        final Path dest = tempDir.resolve("dest2");
        BackupManager.copyFolderRecursively(src.toFile(), dest.toFile());

        assertTrue(Files.isDirectory(dest));
    }
}

