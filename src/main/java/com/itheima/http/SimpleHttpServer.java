package com.itheima.http;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SimpleHttpServer {
    private static final int PORT = 8080;
    private static final String ROOT_PATH = ".";

    public static void main(String[] args) {
        System.out.println("HTTP服务器启动，监听端口: " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[新连接] 客户端: " + clientSocket.getRemoteSocketAddress());

                // 单线程串行处理
                handleRequest(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("服务器异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void handleRequest(Socket clientSocket) {
        try (
            InputStream inputStream = clientSocket.getInputStream();
            OutputStream outputStream = clientSocket.getOutputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
        ) {
            // 1. 读取请求头，直到遇到 \r\n\r\n（处理粘包）
            StringBuilder requestBuilder = new StringBuilder();
            String line;
            int contentLength = 0;

            while ((line = reader.readLine()) != null) {
                System.out.println("[请求行] " + line);

                // 空行表示请求头结束
                if (line.isEmpty()) {
                    break;
                }

                requestBuilder.append(line).append("\r\n");

                // 解析Content-Length（如果有请求体）
                if (line.toLowerCase().startsWith("content-length:")) {
                    contentLength = Integer.parseInt(line.split(":")[1].trim());
                }
            }

            // 如果有请求体，跳过（暂不处理）
            if (contentLength > 0) {
                char[] bodyBuffer = new char[contentLength];
                reader.read(bodyBuffer, 0, contentLength);
            }

            // 2. 解析请求行
            String request = requestBuilder.toString();
            if (request.isEmpty()) {
                System.out.println("[错误] 空请求");
                return;
            }

            String[] lines = request.split("\r\n");
            String requestLine = lines[0];
            String[] parts = requestLine.split(" ");

            if (parts.length < 3) {
                sendErrorResponse(outputStream, 400, "Bad Request");
                return;
            }

            String method = parts[0];
            String path = parts[1];
            String httpVersion = parts[2];

            System.out.println("[解析] 方法=" + method + ", 路径=" + path + ", 版本=" + httpVersion);

            // 3. 处理请求路径
            if (!"GET".equals(method)) {
                sendErrorResponse(outputStream, 405, "Method Not Allowed");
                return;
            }

            // 处理根路径
            if ("/".equals(path)) {
                path = "/index.html";
            }

            // 4. 读取文件并返回响应
            File file = new File(ROOT_PATH, path);
            if (file.exists() && file.isFile()) {
                sendFileResponse(outputStream, file);
            } else {
                sendErrorResponse(outputStream, 404, "Not Found");
            }

        } catch (IOException e) {
            System.err.println("[处理异常] " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("[连接关闭] " + clientSocket.getRemoteSocketAddress());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void sendFileResponse(OutputStream outputStream, File file) throws IOException {
        byte[] content = readFile(file);

        String response = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: text/html; charset=utf-8\r\n" +
                "Content-Length: " + content.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
        outputStream.write(content);
        outputStream.flush();

        System.out.println("[响应] 200 OK, 文件=" + file.getName() + ", 大小=" + content.length);
    }

    private static void sendErrorResponse(OutputStream outputStream, int code, String message) throws IOException {
        String body = "<html><body><h1>" + code + " " + message + "</h1></body></html>";
        byte[] content = body.getBytes(StandardCharsets.UTF_8);

        String response = "HTTP/1.1 " + code + " " + message + "\r\n" +
                "Content-Type: text/html; charset=utf-8\r\n" +
                "Content-Length: " + content.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
        outputStream.write(content);
        outputStream.flush();

        System.out.println("[响应] " + code + " " + message);
    }

    private static byte[] readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }
}
