package com.mk;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {
    static final int MAX_MESSAGE_SIZE = 1024;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(9090);
        System.out.println("Echo server started\nListening on port 9090.....");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client Connected!!");

            new Thread(() -> {
                try {
                    handleClient(clientSocket);
                } catch (IOException e) {
                    System.err.println("I/O Error: " + e.getMessage());
                }
            }).start();
        }
    }

    private static void handleClient(Socket clientSocket) throws IOException {
        try (
        DataInputStream in = new DataInputStream(new BufferedInputStream(clientSocket.getInputStream()));
        DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream()); ) {

            String messageFromClient = "";

            while (true) {
                int messageFromClientLength = in.readInt();

                if (messageFromClientLength > MAX_MESSAGE_SIZE || messageFromClientLength <= 0) {
                    clientSocket.close();
                    break;
                }

                byte[] messageFromClientBytes = new byte[messageFromClientLength];

                in.readFully(messageFromClientBytes);
                messageFromClient = new String(messageFromClientBytes, StandardCharsets.UTF_8);
                System.out.println(messageFromClient);

                out.writeInt(messageFromClientLength);
                out.write(messageFromClientBytes);
                out.flush();
            }
        } catch (EOFException e) {
            System.err.println("Client closed the connection. ");
            System.out.println();
        }
        catch(IOException e) {
            System.err.println("I/O Error: " + e.getMessage());
        } finally {
            clientSocket.close();
        }
    }
}
