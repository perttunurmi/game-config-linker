package configManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigExporterAdditionalTest {

    @TempDir
    private Path tempDir;

    @Test
    public void exportCopiesGameDirToDestination() throws IOException {
        final Path userdata = tempDir.resolve("userdata");
        final Path account = userdata.resolve("123");
        final Path gameDir = account.resolve("730");
        Files.createDirectories(gameDir);
        Files.write(gameDir.resolve("config.txt"), "cfg".getBytes(StandardCharsets.UTF_8));

        App.setConfigPath(userdata.toString());
        App.setAccountID("123");
        App.setGameID("730");

        final Path exportPath = tempDir.resolve("export");
        ConfigExporter.export(exportPath.toFile());

        assertTrue(Files.exists(exportPath.resolve("config.txt")));
    }

    @Test
    public void exportSetsExportPath() {
        final Path exportPath = tempDir.resolve("export_set");
        ConfigExporter.export(exportPath.toFile());

        assertEquals(exportPath.toFile(), ConfigExporter.getExportPath());
    }

    @Test
    public void setExportPathUpdatesValue() {
        final Path exportPath = tempDir.resolve("export_custom");
        ConfigExporter.setExportPath(exportPath.toFile());

        assertEquals(exportPath.toFile(), ConfigExporter.getExportPath());
    }

    @Test
    public void exportCreatesDestinationForEmptyGameDir() throws IOException {
        final Path userdata = tempDir.resolve("userdata2");
        final Path account = userdata.resolve("456");
        final Path gameDir = account.resolve("999");
        Files.createDirectories(gameDir);

        App.setConfigPath(userdata.toString());
        App.setAccountID("456");
        App.setGameID("999");

        final Path exportPath = tempDir.resolve("export_empty");
        ConfigExporter.export(exportPath.toFile());

        assertTrue(Files.exists(exportPath));
    }
}

