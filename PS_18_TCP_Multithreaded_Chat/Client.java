import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    static volatile boolean isWaiting = false;

    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);

        // THREAD 1 (Background): Listen for Server ACKs and broadcasts
        Thread receiveThread = new Thread(new Runnable() {
            public void run() {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    while (true) {
                        String incomingMsg = in.readLine();
                        if (incomingMsg == null) break;

                        if (incomingMsg.equals("SERVER_ACK")) {
                            isWaiting = false;
                            System.out.println("ACK received. You can send next msg:");
                        } else {
                            System.out.println(incomingMsg);
                        }
                    }
                } catch (Exception e) {}
            }
        });
        receiveThread.start();

        // THREAD 2 (Main): Read keyboard and send UNICAST message to Server
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            String myMsg = scanner.nextLine();

            if (isWaiting) {
                System.out.println("Locked! Waiting for Server ACK...");
            } else {
                out.println(myMsg);
                isWaiting = true;
                System.out.println("Message sent. Waiting for Server ACK...");
            }
        }
    }
}