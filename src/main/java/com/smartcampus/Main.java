package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.io.IOException;
import java.net.URI;

// Entry point - starts the embedded Grizzly server with our JAX-RS config
public class Main {

    // base URL where the server runs
    public static final String BASE_URI = "http://localhost:8080/";

    // creates and starts the Grizzly HTTP server with our app config
    public static HttpServer startServer() {
        return GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE_URI),
                new SmartCampusApplication());
    }

    // main method - starts everything up and waits for user to press Enter to stop
    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();

        System.out.println("========================================================");
        System.out.println("   Smart Campus API  —  University of Westminster");
        System.out.println("========================================================");
        System.out.println("   Server started at : " + BASE_URI);
        System.out.println("   Discovery endpoint: " + BASE_URI + "api/v1");
        System.out.println("   Rooms             : " + BASE_URI + "api/v1/rooms");
        System.out.println("   Sensors           : " + BASE_URI + "api/v1/sensors");
        System.out.println("========================================================");
        System.out.println("   Press ENTER to stop the server...");
        System.out.println("========================================================");

        System.in.read();
        server.shutdownNow();
        System.out.println("Server stopped.");
    }
}
