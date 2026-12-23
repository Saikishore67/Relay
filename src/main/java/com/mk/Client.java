package com.mk;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {
    static final int MAX_MESSAGE_SIZE = 1024;
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 9090);
        System.out.println("Connected to server.\n");

        Scanner sc = new Scanner(System.in);
        String message = "";

        try (
        DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        DataOutputStream out = new DataOutputStream(socket.getOutputStream()); ) {

            while (true) {
                System.out.print("Enter message: ");
                message = sc.nextLine();

                if (message.length() <= 0 || message.length() > MAX_MESSAGE_SIZE) {
                    System.out.println("Error: Messages are not permitted.");
                    continue;
                }

                byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);

                if (messageBytes.length <= 0 || messageBytes.length > MAX_MESSAGE_SIZE) {
                    System.out.println("Error: Messages are not permitted.");
                    continue;
                }

                if (message.equals("exit")) {
                    break;
                }

                out.writeInt(messageBytes.length);
                out.write(messageBytes);
                out.flush();

                int messageFromServerLength = in.readInt();
                byte[] messageFromServerBytes = new byte[messageFromServerLength];
                in.readFully(messageFromServerBytes);

                String messageFromServer = new String(messageFromServerBytes, StandardCharsets.UTF_8);
                System.out.println(messageFromServer);
            }

        } catch (IOException e) {
            System.out.println("Socker closing...");
        } finally {
            socket.close();
        }

    }
}
