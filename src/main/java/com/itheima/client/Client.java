package com.itheima.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 9001;

    public static void main(String[] args) {
        try {
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            System.out.println("已连接到服务端: " + socket.getRemoteSocketAddress());

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            Scanner scanner = new Scanner(System.in);

            while (true) {
                System.out.print("输入消息: ");
                String msg = scanner.nextLine();

                out.writeObject(msg);
                out.flush();

                String response = (String) in.readObject();
                System.out.println("服务端回显: " + response);

                if ("bye".equalsIgnoreCase(msg)) {
                    System.out.println("断开连接，退出程序");
                    break;
                }
            }

            socket.close();

        } catch (Exception e) {
            System.err.println("客户端异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
