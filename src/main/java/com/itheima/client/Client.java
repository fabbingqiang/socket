package com.itheima.client;

import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private static Socket socket;
    static boolean socket_status = false;
    public static void main(String[] args) {
        connect();

    }

    private  static  void connect(){
        try {
            socket = new Socket("127.0.0.1",9001);
            socket_status = true;
            ObjectInputStream objectInputStream = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
            new Thread(new Client_listen(socket,objectInputStream)).start();
            new Thread(new Client_send(socket,objectOutputStream)).start();


        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static  void reconnect(){
        while(true){
            System.out.println("reconnect");
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

class Client_listen implements  Runnable{

    private  Socket socket;
    private  ObjectInputStream objectInputStream;

    Client_listen(Socket socket,ObjectInputStream objectInputStream){
        this.socket=socket;
        this.objectInputStream=objectInputStream;
    }
    @Override
    public void run() {
        try {
            while (true) {
                System.out.println(objectInputStream.readObject());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

class Client_send implements Runnable{

    private  Socket socket;
    private  ObjectOutputStream objectOutputStream;

    Client_send(Socket socket,ObjectOutputStream objectOutputStream){
        this.socket=socket;
        this.objectOutputStream=objectOutputStream;
    }
    @Override
    public void run() {
        try {
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println("启动");
                System.out.println("input");
                String string = scanner.nextLine();

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "msg");
                jsonObject.put("content", string);

                objectOutputStream.writeObject(jsonObject);
                objectOutputStream.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}

class  Client_heart implements Runnable{
    private  Socket socket;
    private  ObjectOutputStream objectOutputStream;

    Client_heart(Socket socket,ObjectOutputStream objectOutputStream){
        this.socket=socket;
        this.objectOutputStream=objectOutputStream;
    }
    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(1000);
                System.out.println("111");

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "heart");
                jsonObject.put("content", "111");

                objectOutputStream.writeObject(jsonObject);
                objectOutputStream.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                socket.close();
                Client.socket_status = false;
                Client.reconnect();
            } catch (Exception ee) {
                ee.printStackTrace();
            }
        }

    }
}