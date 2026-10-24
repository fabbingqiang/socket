package com.itheima.server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 9001;
    private static final int THREAD_POOL_SIZE = 10;
    private static final int QUEUE_SIZE = 1; // 有界队列大小为1

    public static void main(String[] args) {
        System.out.println("服务端启动，监听端口: " + PORT);
        System.out.println("线程池大小: " + THREAD_POOL_SIZE);
        System.out.println("队列大小: " + QUEUE_SIZE + " (0表示直接拒绝)");

        // 使用同步队列（零容量）和拒绝策略
        ThreadPoolExecutor threadPool = new ThreadPoolExecutor(
            THREAD_POOL_SIZE,           // 核心线程数
            THREAD_POOL_SIZE,           // 最大线程数
            0L, TimeUnit.MILLISECONDS,  // 空闲线程存活时间
            new SynchronousQueue<>(),   // 同步队列：零容量，直接移交或拒绝
            new ThreadPoolExecutor.AbortPolicy()  // 拒绝策略：抛出异常
        );

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[新连接] 客户端: " + socket.getRemoteSocketAddress());

                try {
                    threadPool.execute(new ClientHandler(socket));
                } catch (RejectedExecutionException e) {
                    System.err.println("[拒绝连接] 线程池已满，拒绝客户端: " + socket.getRemoteSocketAddress());
                    socket.close();
                }
            }
        } catch (IOException e) {
            System.err.println("服务端异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())
        ) {
            while (true) {
                try {
                    String msg = (String) in.readObject();
                    System.out.println("[收到消息] " + socket.getRemoteSocketAddress() + ": " + msg);

                    if ("bye".equalsIgnoreCase(msg)) {
                        System.out.println("[断开连接] 客户端 " + socket.getRemoteSocketAddress() + " 发送 bye");
                        out.writeObject("bye");
                        out.flush();
                        break;
                    }

                    out.writeObject(msg);
                    out.flush();
                    System.out.println("[回显消息] " + socket.getRemoteSocketAddress() + ": " + msg);

                } catch (EOFException e) {
                    System.out.println("[断开连接] 客户端 " + socket.getRemoteSocketAddress() + " 正常关闭");
                    break;
                } catch (SocketException e) {
                    System.out.println("[断开连接] 客户端 " + socket.getRemoteSocketAddress() + " 异常断开: " + e.getMessage());
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("[处理异常] 客户端 " + socket.getRemoteSocketAddress() + ": " + e.getMessage());
        } finally {
            closeSocket();
        }
    }

    private void closeSocket() {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
                System.out.println("[资源清理] Socket 已关闭: " + socket.getRemoteSocketAddress());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
