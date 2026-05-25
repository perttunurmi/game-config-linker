package utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class AccountNameResolverTest {

    @TempDir
    private Path tempDir;

    @Test
    public void resolveAccountNameNullReturnsNull() {
        assertNull(AccountNameResolver.resolveAccountName(null, tempDir.toString()));
    }

    @Test
    public void resolveAccountNameEmptyReturnsEmpty() {
        assertEquals("", AccountNameResolver.resolveAccountName("", tempDir.toString()));
    }

    @Test
    public void resolveAccountNameFromLocalConfig() throws IOException {
        final String accountId = "10001";
        final Path userdata = tempDir.resolve("userdata");
        final Path configDir = userdata.resolve(accountId).resolve("config");
        Files.createDirectories(configDir);

        writePersonaName(configDir.resolve("localconfig.vdf"), "Local User");

        final String result = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertEquals("Local User", result);
    }

    @Test
    public void resolveAccountNameFromConfigWhenLocalMissing() throws IOException {
        final String accountId = "10002";
        final Path userdata = tempDir.resolve("userdata");
        final Path configDir = userdata.resolve(accountId).resolve("config");
        Files.createDirectories(configDir);

        writePersonaName(configDir.resolve("config.vdf"), "Config User");

        final String result = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertEquals("Config User", result);
    }

    @Test
    public void resolveAccountNamePrefersLocalConfig() throws IOException {
        final String accountId = "10003";
        final Path userdata = tempDir.resolve("userdata");
        final Path configDir = userdata.resolve(accountId).resolve("config");
        Files.createDirectories(configDir);

        writePersonaName(configDir.resolve("localconfig.vdf"), "Local Preferred");
        writePersonaName(configDir.resolve("config.vdf"), "Config Secondary");

        final String result = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertEquals("Local Preferred", result);
    }

    @Test
    public void resolveAccountNameCachesResult() throws IOException {
        final String accountId = "10004";
        final Path userdata = tempDir.resolve("userdata");
        final Path configDir = userdata.resolve(accountId).resolve("config");
        Files.createDirectories(configDir);

        final Path localConfig = configDir.resolve("localconfig.vdf");
        writePersonaName(localConfig, "Cached User");

        final String first = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertEquals("Cached User", first);

        Files.delete(localConfig);
        final String second = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertEquals("Cached User", second);
    }

    @Test
    public void resolveAccountNameReadsPersonaNameLine() throws IOException {
        final String accountId = "10005";
        final Path userdata = tempDir.resolve("userdata");
        final Path configDir = userdata.resolve(accountId).resolve("config");
        Files.createDirectories(configDir);

        writePersonaName(configDir.resolve("localconfig.vdf"), "Persona Name");

        final String result = AccountNameResolver.resolveAccountName(accountId, userdata.toString());
        assertNotNull(result);
        assertEquals("Persona Name", result);
    }

    private void writePersonaName(final Path file, final String name) throws IOException {
        Files.write(
                file,
                Collections.singletonList("\"PersonaName\" \"" + name + "\""),
                StandardCharsets.UTF_8);
    }
}

