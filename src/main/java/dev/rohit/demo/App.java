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

public class App {
    public static void main(String[] args) throws Exception {
        File sample = new File("sample.json");
        if (!sample.exists()) {
            Files.write("{\"message\":\"hello\",\"n\":123}".getBytes(Charsets.UTF_8), sample);
        }
        String jsonText = Files.toString(sample, Charsets.UTF_8); 

        JsonParser parser = new JsonParser();
        JsonElement root = JsonParser.parseString(jsonText);
        JsonObject obj = root.getAsJsonObject();
        System.out.println("Local JSON -> message=" + obj.get("message").getAsString());

        try (CloseableHttpClient http = HttpClients.createDefault()) {
            HttpGet get = new HttpGet("https://httpbin.org/json");
            try (CloseableHttpResponse resp = http.execute(get);
                 InputStream in = resp.getEntity().getContent()) {
                String body = IOUtils.toString(in); 
                JsonObject remote = JsonParser.parseString(body).getAsJsonObject(); 
                System.out.println("Remote title=" + remote.get("slideshow")
                        .getAsJsonObject().get("title").getAsString());
            }
        }

        Charset utf8 = Charsets.UTF_8;
        System.out.println("Using charset: " + utf8);
    }
}