package utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GameNameResolver {
    private static final Map<String, String> CACHE = new HashMap<>();
    private static final Pattern VDF_PATH_PATTERN = Pattern.compile("\\\"path\\\"\\s+\\\"([^\\\"]+)\\\"");
    private static final Pattern VDF_NAME_PATTERN = Pattern.compile("\\\"name\\\"\\s+\\\"([^\\\"]+)\\\"");
    private static final Pattern JSON_NAME_PATTERN =
            Pattern.compile("\\\"name\\\"\\s*:\\s*\\\"([^\\\"\\\\]*(?:\\\\.[^\\\"\\\\]*)*)\\\"");

    private GameNameResolver() {
    }

    public static String resolveGameName(final String gameId, final String steamUserdataPath) {
        if (gameId == null || gameId.isEmpty()) {
            return gameId;
        }

        final String cached = CACHE.get(gameId);
        if (cached != null) {
            return cached;
        }

        String name = findLocalName(gameId, steamUserdataPath);
        if (name == null) {
            name = fetchRemoteName(gameId);
        }

        if (name == null || name.isEmpty()) {
            name = gameId;
        }

        CACHE.put(gameId, name);
        return name;
    }

    private static String findLocalName(final String gameId, final String steamUserdataPath) {
        if (steamUserdataPath == null || steamUserdataPath.isEmpty()) {
            return null;
        }

        final File userdataDir = new File(steamUserdataPath);
        final File steamRoot = userdataDir.getParentFile();
        if (steamRoot == null || !steamRoot.isDirectory()) {
            return null;
        }

        for (final File steamAppsDir : getSteamAppsDirs(steamRoot)) {
            final File manifest = new File(steamAppsDir, "appmanifest_" + gameId + ".acf");
            final String name = readManifestName(manifest);
            if (name != null && !name.isEmpty()) {
                return name;
            }
        }

        return null;
    }

    private static List<File> getSteamAppsDirs(final File steamRoot) {
        final List<File> steamAppsDirs = new ArrayList<>();
        final File defaultSteamApps = new File(steamRoot, "steamapps");
        steamAppsDirs.add(defaultSteamApps);

        final File libraryFolders = new File(defaultSteamApps, "libraryfolders.vdf");
        if (!libraryFolders.isFile()) {
            return steamAppsDirs;
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(new FileInputStream(libraryFolders), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final Matcher matcher = VDF_PATH_PATTERN.matcher(line);
                if (matcher.find()) {
                    final String path = unescapeVdfPath(matcher.group(1));
                    if (path != null && !path.isEmpty()) {
                        steamAppsDirs.add(new File(path, "steamapps"));
                    }
                }
            }
        } catch (final Exception ignored) {
            return steamAppsDirs;
        }

        return steamAppsDirs;
    }

    private static String readManifestName(final File manifest) {
        if (!manifest.isFile()) {
            return null;
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(new FileInputStream(manifest), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final Matcher matcher = VDF_NAME_PATTERN.matcher(line);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (final Exception ignored) {
            return null;
        }

        return null;
    }

    private static String fetchRemoteName(final String gameId) {
        final String urlString = "https://store.steampowered.com/api/appdetails?appids=" + gameId;

        HttpURLConnection connection = null;
        try {
            final URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(5000);

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                final StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return parseAppNameFromResponse(response.toString());
            }
        } catch (final Exception ignored) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String parseAppNameFromResponse(final String response) {
        if (response == null || response.isEmpty()) {
            return null;
        }

        int startIndex = response.indexOf("\"data\"");
        if (startIndex < 0) {
            startIndex = 0;
        }

        final Matcher matcher = JSON_NAME_PATTERN.matcher(response);
        if (matcher.find(startIndex)) {
            return unescapeJsonString(matcher.group(1));
        }

        return null;
    }

    private static String unescapeVdfPath(final String path) {
        if (path == null) {
            return null;
        }
        return path.replace("\\\\", "\\");
    }

    private static String unescapeJsonString(final String value) {
        if (value == null || value.indexOf('\\') < 0) {
            return value;
        }

        final StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            final char ch = value.charAt(i);
            if (ch != '\\' || i + 1 >= value.length()) {
                result.append(ch);
                continue;
            }

            final char next = value.charAt(++i);
            switch (next) {
                case '"':
                    result.append('"');
                    break;
                case '\\':
                    result.append('\\');
                    break;
                case '/':
                    result.append('/');
                    break;
                case 'b':
                    result.append('\b');
                    break;
                case 'f':
                    result.append('\f');
                    break;
                case 'n':
                    result.append('\n');
                    break;
                case 'r':
                    result.append('\r');
                    break;
                case 't':
                    result.append('\t');
                    break;
                case 'u':
                    if (i + 4 < value.length()) {
                        final String hex = value.substring(i + 1, i + 5);
                        try {
                            result.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        } catch (final NumberFormatException ignored) {
                            result.append('u');
                        }
                    } else {
                        result.append('u');
                    }
                    break;
                default:
                    result.append(next);
                    break;
            }
        }

        return result.toString();
    }
}
