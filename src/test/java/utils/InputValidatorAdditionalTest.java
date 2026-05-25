package utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InputValidatorAdditionalTest {

    @TempDir
    private Path tempDir;

    @Test
    public void validateAccountIdRejectsLetters() {
        assertThrows(InvalidAccountIdException.class, () -> InputValidator.validateAccountId("abc"));
    }

    @Test
    public void validateAccountIdRejectsEmpty() {
        assertThrows(InvalidAccountIdException.class, () -> InputValidator.validateAccountId(""));
    }

    @Test
    public void validateAccountIdAcceptsDigits() {
        assertDoesNotThrow(() -> InputValidator.validateAccountId("123456"));
    }

    @Test
    public void validateConfigPathStringThrowsOnMissing() {
        final Path missing = tempDir.resolve("missing");
        assertThrows(InvalidConfigPathException.class, () -> InputValidator.validateConfigPath(missing.toString()));
    }

    @Test
    public void validateConfigPathFileThrowsOnFile() throws IOException {
        final Path file = tempDir.resolve("file.txt");
        Files.write(file, "data".getBytes());
        assertThrows(InvalidConfigPathException.class, () -> InputValidator.validateConfigPath(file.toFile()));
    }

    @Test
    public void validateAccountFolderThrowsOnMissingConfigPath() {
        final Path configPath = tempDir.resolve("userdata_missing");
        assertThrows(
                InvalidConfigPathException.class,
                () -> InputValidator.validateAccountFolder("123", configPath.toString()));
    }

    @Test
    public void validateAccountFolderThrowsOnMissingAccount() throws IOException {
        final Path configPath = tempDir.resolve("userdata");
        Files.createDirectories(configPath);

        assertThrows(
                InvalidAccountIdException.class,
                () -> InputValidator.validateAccountFolder("123", configPath.toFile()));
    }

    @Test
    public void validateAccountFolderAcceptsValidFolder() throws IOException {
        final Path configPath = tempDir.resolve("userdata");
        final Path accountPath = configPath.resolve("123");
        Files.createDirectories(accountPath);

        assertDoesNotThrow(() -> InputValidator.validateAccountFolder("123", configPath.toFile()));
    }

    @Test
    public void validateGameIdThrowsWhenMissing() throws IOException {
        final Path accountPath = tempDir.resolve("userdata").resolve("123");
        Files.createDirectories(accountPath);

        assertThrows(
                InvalidGameIdException.class,
                () -> InputValidator.validateGameId(accountPath.toFile(), "999"));
    }
}
