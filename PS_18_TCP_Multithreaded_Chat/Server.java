import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {
    static PrintWriter[] clientWriters = new PrintWriter[10];
    static int clientCounter = 1;

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("TCP Server Started! Waiting for clients...");
        System.out.println("(Type 'ack <id>' to unlock a client, or any text to broadcast)");

        // THREAD 1: Server keyboard -> Send ACK or BROADCAST to all clients
        Thread broadcastThread = new Thread(new Runnable() {
            public void run() {
                Scanner serverScanner = new Scanner(System.in);
                while (true) {
                    String serverMsg = serverScanner.nextLine();

                    if (serverMsg.startsWith("ack ")) {
                        int targetId = Integer.parseInt(serverMsg.substring(4).trim());
                        if (targetId >= 1 && targetId < clientWriters.length && clientWriters[targetId] != null) {
                            clientWriters[targetId].println("SERVER_ACK");
                            System.out.println(">>> ACK sent to Client " + targetId);
                        } else {
                            System.out.println("Client " + targetId + " not found.");
                        }
                    } else {
                        for (int i = 1; i < clientWriters.length; i++) {
                            if (clientWriters[i] != null) {
                                clientWriters[i].println("Server: " + serverMsg);
                            }
                        }
                    }
                }
            }
        });
        broadcastThread.start();

        // MAIN THREAD: Accept new clients
        while (true) {
            Socket socket = serverSocket.accept();
            int myId = clientCounter++;

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            clientWriters[myId] = out;

            out.println("Welcome! You are Client " + myId);
            System.out.println("--- Client " + myId + " joined the server! ---");

            // THREAD 2: Listen to this client -> UNICAST (only server sees it)
            Thread clientListener = new Thread(new Runnable() {
                public void run() {
                    try {
                        while (true) {
                            String msg = in.readLine();
                            if (msg == null) break;
                            System.out.println("Client " + myId + ": " + msg);
                        }
                    } catch (Exception e) {}
                }
            });
            clientListener.start();
        }
    }
}