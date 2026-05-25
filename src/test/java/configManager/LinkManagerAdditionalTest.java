package configManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LinkManagerAdditionalTest {

    @TempDir
    private Path tempDir;

    @Test
    public void isSymbolicLinkFalseForRegularFile() throws IOException {
        final Path file = tempDir.resolve("file.txt");
        Files.write(file, "data".getBytes());

        assertFalse(LinkManager.isSymbolicLink(file.toFile()));
    }

    @Test
    public void removeLinkDeletesRegularFile() throws IOException {
        final Path file = tempDir.resolve("delete.txt");
        Files.write(file, "data".getBytes());

        LinkManager.removeLink(file.toFile());

        assertFalse(Files.exists(file));
    }

    @Test
    public void getLinkTargetReturnsNullForRegularFile() throws IOException {
        final Path file = tempDir.resolve("regular.txt");
        Files.write(file, "data".getBytes());

        assertNull(LinkManager.getLinkTarget(file.toFile()));
    }

    @Test
    public void createLinkDoesNothingWhenDestExists() throws IOException {
        final Path src = tempDir.resolve("src.txt");
        final Path dest = tempDir.resolve("dest.txt");
        Files.write(src, "data".getBytes());
        Files.write(dest, "existing".getBytes());

        LinkManager.createLink(src.toFile(), dest.toFile());

        assertTrue(Files.exists(dest));
        assertFalse(LinkManager.isSymbolicLink(dest.toFile()));
    }
}

