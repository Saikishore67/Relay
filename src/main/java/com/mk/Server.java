package com.mk;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class Server {
    static final int MAX_MESSAGE_SIZE = 1024;
    static final int MAX_CLIENTS = 3;

    public static void main(String[] args) throws IOException, InterruptedException {
        ServerSocket serverSocket = new ServerSocket(9090);
        ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTS);
        Semaphore slots = new Semaphore(MAX_CLIENTS);
        System.out.println("Echo server started\nListening on port 9090.....");

        while (true) {
            slots.acquire();
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                slots.release();
                throw e;
            }
            System.out.println("Client Connected!!");

            pool.submit(() -> {
                try {
                    handleClient(clientSocket);
                } catch (IOException e) {
                    System.err.println("I/O Error: " + e.getMessage());
                } finally {
                    slots.release();
                    System.out.println("Slots available: " + slots.availablePermits());
                }
            });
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
