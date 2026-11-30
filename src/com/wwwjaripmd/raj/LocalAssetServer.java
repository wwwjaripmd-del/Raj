package com.wwwjaripmd.raj;

import android.content.res.AssetManager;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.util.Locale;

/** Serves the user-provided Vite production bundle from app assets on loopback only. */
final class LocalAssetServer {
    static final int PORT = 8765;
    static final String BASE_URL = "http://127.0.0.1:" + PORT + "/";

    private final AssetManager assets;
    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread serverThread;

    LocalAssetServer(AssetManager assets) {
        this.assets = assets;
    }

    boolean hasWebBundle() {
        try {
            for (String name : assets.list("www")) {
                if ("index.html".equals(name)) return true;
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    synchronized void start() throws IOException {
        if (running) return;
        serverSocket = new ServerSocket(PORT, 16, InetAddress.getByName("127.0.0.1"));
        running = true;
        serverThread = new Thread(new Runnable() {
            @Override public void run() {
                while (running) {
                    try {
                        final Socket client = serverSocket.accept();
                        Thread worker = new Thread(new Runnable() {
                            @Override public void run() { serve(client); }
                        }, "game-http-client");
                        worker.setDaemon(true);
                        worker.start();
                    } catch (IOException e) {
                        if (running) e.printStackTrace();
                    }
                }
            }
        }, "game-http-server");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    synchronized void stop() {
        running = false;
        if (serverSocket != null) {
            try { serverSocket.close(); } catch (IOException ignored) {}
            serverSocket = null;
        }
    }

    private void serve(Socket socket) {
        try {
            socket.setSoTimeout(15000);
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream());
            String requestLine = readLine(in);
            if (requestLine == null) return;
            String[] parts = requestLine.split(" ");
            if (parts.length < 2 || !("GET".equals(parts[0]) || "HEAD".equals(parts[0]))) {
                respond(out, 405, "Method Not Allowed", "text/plain; charset=utf-8", "Only GET and HEAD are supported.", false);
                return;
            }
            String rawPath = parts[1];
            int query = rawPath.indexOf('?');
            if (query >= 0) rawPath = rawPath.substring(0, query);
            String path;
            try { path = URLDecoder.decode(rawPath, "UTF-8"); }
            catch (Exception e) { path = "/"; }
            while (path.startsWith("/")) path = path.substring(1);
            if (path.length() == 0) path = "index.html";
            if (path.contains("..") || path.indexOf('\\') >= 0) {
                respond(out, 400, "Bad Request", "text/plain; charset=utf-8", "Invalid path.", false);
                return;
            }

            InputStream body;
            try {
                body = assets.open("www/" + path, AssetManager.ACCESS_STREAMING);
            } catch (IOException missing) {
                // Client-side routes in a single-page app should return the app entry point.
                if (!path.contains(".")) {
                    try { body = assets.open("www/index.html", AssetManager.ACCESS_STREAMING); }
                    catch (IOException noIndex) {
                        respond(out, 404, "Not Found", "text/plain; charset=utf-8", "Bundle not found.", false);
                        return;
                    }
                } else {
                    respond(out, 404, "Not Found", "text/plain; charset=utf-8", "File not found.", false);
                    return;
                }
            }

            String mime = mimeType(path);
            String headers = "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: " + mime + "\r\n" +
                    "Cache-Control: no-cache\r\n" +
                    "X-Content-Type-Options: nosniff\r\n" +
                    "Connection: close\r\n\r\n";
            out.write(headers.getBytes("UTF-8"));
            if (!"HEAD".equals(parts[0])) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = body.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            body.close();
            out.flush();
        } catch (IOException ignored) {
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private static String readLine(InputStream in) throws IOException {
        StringBuilder line = new StringBuilder();
        int value;
        while ((value = in.read()) != -1) {
            if (value == '\n') break;
            if (value != '\r' && line.length() < 8192) line.append((char) value);
        }
        return line.length() == 0 && value == -1 ? null : line.toString();
    }

    private static void respond(BufferedOutputStream out, int code, String status, String mime,
                                String message, boolean headOnly) throws IOException {
        byte[] body = message.getBytes("UTF-8");
        out.write(("HTTP/1.1 " + code + " " + status + "\r\n" +
                "Content-Type: " + mime + "\r\n" +
                "Content-Length: " + body.length + "\r\n" +
                "Connection: close\r\n\r\n").getBytes("UTF-8"));
        if (!headOnly) out.write(body);
        out.flush();
    }

    private static String mimeType(String path) {
        String name = path.toLowerCase(Locale.US);
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".js") || name.endsWith(".mjs")) return "text/javascript; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".json") || name.endsWith(".webmanifest")) return "application/json; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".ico")) return "image/x-icon";
        if (name.endsWith(".woff2")) return "font/woff2";
        if (name.endsWith(".woff")) return "font/woff";
        if (name.endsWith(".ttf")) return "font/ttf";
        if (name.endsWith(".mp3")) return "audio/mpeg";
        if (name.endsWith(".ogg")) return "audio/ogg";
        if (name.endsWith(".wav")) return "audio/wav";
        if (name.endsWith(".wasm")) return "application/wasm";
        if (name.endsWith(".txt")) return "text/plain; charset=utf-8";
        return "application/octet-stream";
    }
}
