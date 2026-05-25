package utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AccountNameResolver {
    private static final Map<String, String> CACHE = new HashMap<>();
    private static final Pattern PERSONA_NAME_PATTERN =
            Pattern.compile("\"personaname\"\\s+\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern XML_NAME_PATTERN =
            Pattern.compile("<steamID>([^<]+)</steamID>", Pattern.CASE_INSENSITIVE);
    private static final Pattern XML_CDATA_PATTERN =
            Pattern.compile("<steamID><!\\[CDATA\\[(.*?)]]></steamID>", Pattern.CASE_INSENSITIVE);

    private AccountNameResolver() {
    }

    public static String resolveAccountName(final String accountId, final String steamUserdataPath) {
        if (accountId == null || accountId.isEmpty()) {
            return accountId;
        }

        final String cached = CACHE.get(accountId);
        if (cached != null) {
            return cached;
        }

        String name = findLocalName(accountId, steamUserdataPath);
        if (name == null) {
            name = fetchRemoteName(accountId);
        }

        if (name == null || name.isEmpty()) {
            name = accountId;
        }

        CACHE.put(accountId, name);
        return name;
    }

    private static String findLocalName(final String accountId, final String steamUserdataPath) {
        if (steamUserdataPath == null || steamUserdataPath.isEmpty()) {
            return null;
        }

        final File accountDir = new File(steamUserdataPath, accountId);
        if (!accountDir.isDirectory()) {
            return null;
        }

        final File configDir = new File(accountDir, "config");
        final File localConfig = new File(configDir, "localconfig.vdf");
        String name = readPersonaName(localConfig);
        if (name != null && !name.isEmpty()) {
            return name;
        }

        final File config = new File(configDir, "config.vdf");
        name = readPersonaName(config);
        if (name != null && !name.isEmpty()) {
            return name;
        }

        return null;
    }

    private static String readPersonaName(final File file) {
        if (!file.isFile()) {
            return null;
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final Matcher matcher = PERSONA_NAME_PATTERN.matcher(line);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (final Exception ignored) {
            return null;
        }

        return null;
    }

    private static String fetchRemoteName(final String accountId) {
        final long steamId64 = toSteamId64(accountId);
        if (steamId64 == 0L) {
            return null;
        }

        final String urlString = "https://steamcommunity.com/profiles/" + steamId64 + "?xml=1";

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
                return parseSteamNameFromResponse(response.toString());
            }
        } catch (final Exception ignored) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static long toSteamId64(final String accountId) {
        try {
            final long id = Long.parseLong(accountId);
            return 76561197960265728L + id;
        } catch (final NumberFormatException error) {
            return 0L;
        }
    }

    private static String parseSteamNameFromResponse(final String response) {
        if (response == null || response.isEmpty()) {
            return null;
        }

        final Matcher cdataMatcher = XML_CDATA_PATTERN.matcher(response);
        if (cdataMatcher.find()) {
            return cdataMatcher.group(1);
        }

        final Matcher matcher = XML_NAME_PATTERN.matcher(response);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }
}

