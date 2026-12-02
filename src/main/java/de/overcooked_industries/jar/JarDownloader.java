package de.overcooked_industries.jar;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Objects;
import java.util.jar.JarFile;

public class JarDownloader {
    private static final String VERSION_MANIFEST_LINK = "https://piston-meta.mojang.com/mc/game/version_manifest.json";
    private static final String JAR_FILE_ENDING = ".jar";
    private static final int SUCCESSFUL_REQUEST = 200;

    public static void downloadJar(String url, String fileName) {
        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == SUCCESSFUL_REQUEST) {
                Path filePath = Paths.get(fileName);
                Files.write(filePath, response.body());
            }

        } catch (Exception _) {
        }
    }

    public static JarFile downloadMinecraftJarIfAbsent(String versionString) throws IOException {
        if (!Files.exists(Path.of("client-" + versionString + JAR_FILE_ENDING))) {
            downloadMinecraftJar(versionString);
        }
        return new JarFile("client-" + versionString + JAR_FILE_ENDING);
    }

    /// Downloads the client.jar of a Minecraft version by [String].
    /// @param versionString the [String] representation of the version to download
    public static void downloadMinecraftJar(String versionString) {
        String manifestOfVersions = JarDownloader.getWebsiteAsString(JarDownloader.VERSION_MANIFEST_LINK);
        if(manifestOfVersions == null) return;

        String urlToVersion = null;
        var manifestJson = JsonParser.parseString(manifestOfVersions);

        outermost:
        for (Map.Entry<String, JsonElement> element : manifestJson.getAsJsonObject().entrySet()) {
            if (!Objects.equals(element.getKey(), "versions")) continue;

            for (JsonElement versionData : element.getValue().getAsJsonArray()) {

                for (Map.Entry<String, JsonElement> field : versionData.getAsJsonObject().entrySet()) {

                    if (Objects.equals(field.getKey(), "id") && Objects.equals(field.getValue().getAsString(), versionString)) {
                        urlToVersion = versionData.getAsJsonObject().get("url").getAsString();
                        break outermost;
                    }
                }
            }
        }

        String theManifestOfTheVersion = JarDownloader.getWebsiteAsString(urlToVersion);
        if(theManifestOfTheVersion == null) return;

        var thisManifestsVersionManifest = JsonParser.parseString(theManifestOfTheVersion);

        thisManifestsVersionManifest.getAsJsonObject().entrySet().forEach(element -> {
            if (Objects.equals(element.getKey(), "downloads")) {
                element.getValue().getAsJsonObject().entrySet().forEach(download -> {
                    if (Objects.equals(download.getKey(), "client")) {
                        download.getValue().getAsJsonObject().entrySet().forEach(clientAttributes -> {
                            if (Objects.equals(clientAttributes.getKey(), "url")) {
                                var urlOfJar = clientAttributes.getValue().getAsString();
                                JarDownloader.downloadJar(urlOfJar, "client-" + versionString + JAR_FILE_ENDING);
                            }
                        });
                    }
                });
            }
        });
    }

    public static String getWebsiteAsString(String link)  {
        if(link == null) return null;

        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder().uri(URI.create(link)).build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == SUCCESSFUL_REQUEST) {
                return new String(response.body());
            }

        } catch (Exception _) {
        }

       return null;
    }

}
