package com.mk;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Server {
    static final int MAX_MESSAGE_SIZE = 1024;
    static final int MAX_CLIENTS = 1;
    static final int MAX_WAITING = 1;
    static final int CLIENT_TIMEOUT_MS = 60_000;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(9090);
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                MAX_CLIENTS,
                MAX_CLIENTS,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(MAX_WAITING),
                new ThreadPoolExecutor.AbortPolicy());
        System.out.println("Echo server started\nListening on port 9090.....");

        while (true) {
            Socket clientSocket = serverSocket.accept();

            if (pool.getPoolSize() >= MAX_CLIENTS && pool.getQueue().remainingCapacity() == 0) {
                rejectClient(clientSocket);
                continue;
            }

            clientSocket.setSoTimeout(CLIENT_TIMEOUT_MS);

            try {
                pool.execute(() -> {
                    try {
                        handleClient(clientSocket);
                    } catch (IOException e) {
                        System.err.println("I/O Error: " + e.getMessage());
                    }
                });
                System.out.println("Client Connected!!");
            } catch (RejectedExecutionException e) {
                rejectClient(clientSocket);
            }
        }
    }

    private static void rejectClient(Socket clientSocket) throws IOException {
        String message = "Waiting queue is full connection closing";
        byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);

        try {
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
            out.writeInt(messageBytes.length);
            out.write(messageBytes);
            out.flush();
        } finally {
            System.err.println("Waiting queue full. Closing connection.");
            clientSocket.close();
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
        } catch (SocketTimeoutException e) {
            System.err.println("Client timed out. ");
            System.out.println();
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
