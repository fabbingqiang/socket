package com.itheima.server;

import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) {
        System.out.println("1");
        try {
            ServerSocket serverSocket = new ServerSocket(9001);
            while (true){
                Socket socket = serverSocket.accept();
                new Thread(new Server_send(socket)).start();
                new Thread(new Server_listen(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class Server_listen implements Runnable {
    private Socket socket;

    public Server_listen(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        // 使用 try-with-resources 确保 ObjectInputStream 自动关闭
        try (ObjectInputStream objectInputStream = new ObjectInputStream(socket.getInputStream())) {
            System.out.println("客户端已连接：" + socket.getRemoteSocketAddress());

            while (true) {
                try {
                    // 阻塞读取对象，直到客户端发送数据或关闭连接
                    Object obj = objectInputStream.readObject();
                    System.out.println("收到消息：" + obj);
                } catch (java.io.EOFException e) {
                    // 客户端正常关闭连接（流结束），视为正常退出
                    System.out.println("客户端正常断开连接");
                    break;
                } catch (java.net.SocketException e) {
                    // 处理 Connection reset 等网络异常，视为连接意外中断
                    System.out.println("连接异常重置或关闭：" + e.getMessage());
                    break;
                }
            }
        } catch (Exception e) {
            // 仅在其他非预期异常时打印堆栈（如序列化失败）
            System.err.println("服务端处理异常：" + e.getMessage());
            e.printStackTrace();
        } finally {
            // 确保最终关闭 Socket 释放资源
            if (socket != null && !socket.isClosed()) {
                try {
                    socket.close();
                    System.out.println("Socket 已关闭");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}


class Server_send implements Runnable{
    private Socket socket;

    Server_send(Socket socket){
        this.socket=socket;
    }

    @Override
    public void run() {
        try {
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(socket.getOutputStream());

            Scanner scanner = new Scanner(System.in);
            while (true){
                System.out.println("input");
                String string = scanner.nextLine();
                
                if ("exit".equals(string)) {
                    break;
                }

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type","msg");
                jsonObject.put("content",string);

                objectOutputStream.writeObject(jsonObject);
                objectOutputStream.flush();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                try {
                    socket.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

    }
}