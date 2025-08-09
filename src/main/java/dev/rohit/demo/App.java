package dev.rohit.demo;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class App {
    public static void main(String[] args) throws Exception {
        File sample = new File("sample.json");
        if (!sample.exists()) {
            Files.write("{\"message\":\"hello\",\"n\":123}".getBytes(StandardCharsets.UTF_8), sample);
        }
        String jsonText = Files.asCharSource(sample, StandardCharsets.UTF_8).read(); 

        JsonParser parser = new JsonParser();
        JsonElement root = parser.parse(jsonText);
        JsonObject obj = root.getAsJsonObject();
        System.out.println("Local JSON -> message=" + obj.get("message").getAsString());

        try (CloseableHttpClient http = HttpClients.createDefault()) {
            HttpGet get = new HttpGet("https://httpbin.org/json");
            try (CloseableHttpResponse resp = http.execute(get);
                 InputStream in = resp.getEntity().getContent()) {
                String body = IOUtils.toString(in); 
                JsonObject remote = parser.parse(body).getAsJsonObject(); 
                System.out.println("Remote title=" + remote.get("slideshow")
                        .getAsJsonObject().get("title").getAsString());
            }
        }

        Charset utf8 = StandardCharsets.UTF_8;
        System.out.println("Using charset: " + utf8);
    }
}