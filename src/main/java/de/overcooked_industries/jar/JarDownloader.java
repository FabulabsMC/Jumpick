package de.overcooked_industries.jar;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarFile;

public class JarDownloader {
    private static final String VERSION_MANIFEST_LINK = "https://piston-meta.mojang.com/mc/game/version_manifest.json";

    public static void downloadJar(String url, String fileName) {
        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200) {
                Path filePath = Paths.get(fileName);
                Files.write(filePath, response.body());
            }

        } catch (Exception _) {
        }
    }

    public static JarFile downloadIfAbsent(String url, String fileName) throws IOException {
        if (!Files.exists(Path.of(fileName))) {
            JarDownloader.downloadJar(url, fileName);
        }
        return new JarFile(fileName);
    }

    public static JarFile downloadMinecraftJarIfAbsent(String versionString) throws IOException {
        if (!Files.exists(Path.of("client-" + versionString + ".jar"))) {
            JarDownloader.downloadMinecraftJar(versionString);
        }
        return new JarFile("client-" + versionString + ".jar");
    }

    /// Downloads the client.jar of a Minecraft version by [String].
    /// @param versionString the [String] representation of the version to download
    /// @return whether the operation was successful
    public static boolean downloadMinecraftJar(String versionString) {
        String manifestOfVersions = getWebsiteAsString(VERSION_MANIFEST_LINK);
        if(manifestOfVersions == null) return false;

        AtomicReference<String> urlToVersion = new AtomicReference<>();
        var jsonElement = JsonParser.parseString(manifestOfVersions);
        jsonElement.getAsJsonObject().entrySet().forEach(element -> {
            if (Objects.equals(element.getKey(), "versions")) {
                element.getValue().getAsJsonArray().iterator().forEachRemaining(versionData -> versionData.getAsJsonObject().entrySet().forEach(field -> {
                    if (Objects.equals(field.getKey(), "id") && Objects.equals(field.getValue().getAsString(), versionString)) {
                        urlToVersion.set(versionData.getAsJsonObject().get("url").getAsString());
                    }
                }));
            }
        });
        String theManifestOfTheVersion = getWebsiteAsString(urlToVersion.get());
        if(theManifestOfTheVersion == null) return false;

        jsonElement = JsonParser.parseString(theManifestOfTheVersion);
        jsonElement.getAsJsonObject().entrySet().forEach(element -> {
            if (Objects.equals(element.getKey(), "downloads")) {
                element.getValue().getAsJsonObject().entrySet().forEach(download -> {
                    if (Objects.equals(download.getKey(), "client")) {
                        download.getValue().getAsJsonObject().entrySet().forEach(clientAttributes -> {
                            if (Objects.equals(clientAttributes.getKey(), "url")) {
                                var urlOfJar = clientAttributes.getValue().getAsString();
                                downloadJar(urlOfJar, "client-" + versionString + ".jar");
                            }
                        });
                    }
                });
            }
        });
        return false;
    }

    public static String getWebsiteAsString(String link)  {
        if(link == null) return null;

        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder().uri(URI.create(link)).build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200) {
                return new String(response.body());
            }

        } catch (Exception _) {
        }

       return null;
    }

}
