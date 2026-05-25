package utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class GameNameResolverTest {

    @TempDir
    private Path tempDir;

    @Test
    public void resolveGameNameNullReturnsNull() {
        assertNull(GameNameResolver.resolveGameName(null, tempDir.toString()));
    }

    @Test
    public void resolveGameNameEmptyReturnsEmpty() {
        assertEquals("", GameNameResolver.resolveGameName("", tempDir.toString()));
    }

    @Test
    public void resolveGameNameFromDefaultSteamApps() throws IOException {
        final Path steamRoot = tempDir.resolve("SteamRoot");
        final Path steamApps = steamRoot.resolve("steamapps");
        Files.createDirectories(steamApps);
        writeManifest(steamApps, "111000", "Test Game Default");

        final Path userdata = steamRoot.resolve("userdata");
        Files.createDirectories(userdata);

        final String result = GameNameResolver.resolveGameName("111000", userdata.toString());
        assertEquals("Test Game Default", result);
    }

    @Test
    public void resolveGameNameFromLibraryFolder() throws IOException {
        final Path steamRoot = tempDir.resolve("SteamRootLib");
        final Path steamApps = steamRoot.resolve("steamapps");
        Files.createDirectories(steamApps);

        final Path library = tempDir.resolve("ExtraLibrary");
        final Path librarySteamApps = library.resolve("steamapps");
        Files.createDirectories(librarySteamApps);
        writeManifest(librarySteamApps, "222000", "Test Game Library");

        final Path libraryFolders = steamApps.resolve("libraryfolders.vdf");
        final String escapedPath = library.toString().replace("\\", "\\\\");
        Files.write(
                libraryFolders,
                Collections.singletonList("\"path\" \"" + escapedPath + "\""),
                StandardCharsets.UTF_8);

        final Path userdata = steamRoot.resolve("userdata");
        Files.createDirectories(userdata);

        final String result = GameNameResolver.resolveGameName("222000", userdata.toString());
        assertEquals("Test Game Library", result);
    }

    @Test
    public void resolveGameNameCachesResult() throws IOException {
        final Path steamRoot = tempDir.resolve("SteamRootCache");
        final Path steamApps = steamRoot.resolve("steamapps");
        Files.createDirectories(steamApps);
        final Path manifest = writeManifest(steamApps, "333000", "Cached Game");

        final Path userdata = steamRoot.resolve("userdata");
        Files.createDirectories(userdata);

        final String first = GameNameResolver.resolveGameName("333000", userdata.toString());
        assertEquals("Cached Game", first);

        Files.delete(manifest);
        final String second = GameNameResolver.resolveGameName("333000", userdata.toString());
        assertEquals("Cached Game", second);
    }

    @Test
    public void resolveGameNameReadsManifestName() throws IOException {
        final Path steamRoot = tempDir.resolve("SteamRootManifest");
        final Path steamApps = steamRoot.resolve("steamapps");
        Files.createDirectories(steamApps);
        writeManifest(steamApps, "444000", "Manifest Name");

        final Path userdata = steamRoot.resolve("userdata");
        Files.createDirectories(userdata);

        final String result = GameNameResolver.resolveGameName("444000", userdata.toString());
        assertNotNull(result);
        assertEquals("Manifest Name", result);
    }

    private Path writeManifest(final Path steamApps, final String gameId, final String name)
            throws IOException {
        final Path manifest = steamApps.resolve("appmanifest_" + gameId + ".acf");
        Files.write(
                manifest,
                Collections.singletonList("\"name\" \"" + name + "\""),
                StandardCharsets.UTF_8);
        return manifest;
    }
}

