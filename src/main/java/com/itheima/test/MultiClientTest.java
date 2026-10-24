package com.itheima.test;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class MultiClientTest {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 9001;

    public static void main(String[] args) throws Exception {
        System.out.println("启动11个客户端测试...");
        System.out.println("线程池大小为10，队列大小为1");
        System.out.println("前10个客户端保持连接（不发送bye），第11个应该被拒绝");
        System.out.println();

        List<Socket> sockets = new ArrayList<>();

        // 先启动10个客户端，保持连接
        for (int i = 1; i <= 10; i++) {
            try {
                System.out.println("[客户端 " + i + "] 正在连接...");
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                sockets.add(socket);

                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                // 发送消息
                String msg = "Hello from Client " + i;
                out.writeObject(msg);
                out.flush();

                // 接收回显
                String response = (String) in.readObject();
                System.out.println("[客户端 " + i + "] 连接成功，收到回显: " + response);

                // 不发送bye，保持连接
                Thread.sleep(200);

            } catch (Exception e) {
                System.err.println("[客户端 " + i + "] 异常: " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("===== 10个客户端已保持连接 =====");
        System.out.println();

        // 第11个客户端
        System.out.println("[客户端 11] 正在连接...");
        try {
            Socket socket11 = new Socket(SERVER_HOST, SERVER_PORT);
            ObjectOutputStream out = new ObjectOutputStream(socket11.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket11.getInputStream());

            String msg = "Hello from Client 11";
            out.writeObject(msg);
            out.flush();

            String response = (String) in.readObject();
            System.out.println("[客户端 11] 连接成功，收到回显: " + response);

            out.writeObject("bye");
            out.flush();
            socket11.close();

        } catch (Exception e) {
            System.err.println("[客户端 11] 异常: " + e.getMessage());
            System.out.println("===== 第11个客户端被拒绝 =====");
        }

        System.out.println();
        System.out.println("清理前10个客户端...");
        for (int i = 0; i < sockets.size(); i++) {
            try {
                Socket socket = sockets.get(i);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                out.writeObject("bye");
                out.flush();
                in.readObject();
                socket.close();
                System.out.println("[客户端 " + (i + 1) + "] 已断开");
            } catch (Exception e) {
                System.err.println("[客户端 " + (i + 1) + "] 断开异常: " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("测试完成");
    }
}
