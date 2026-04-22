package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.net.URI;

public class Main {

    // Base API URI
    public static final String BASE_URI = "http://localhost:8080/api/v1/";

    // Start server
    public static HttpServer startServer() {

        final ResourceConfig rc = new ResourceConfig()
                .packages("com.smartcampus"); // Scans all resource classes

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) {

        final HttpServer server = startServer();

        System.out.println("Server started at " + BASE_URI);
        System.out.println("Press ENTER to stop...");

        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }

        server.shutdownNow();
    }
}