import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {
    public static void main(String[] args) {
        final int PORT = 5000;
        final int TIMEOUT = 10000; // 10 seconds

        try (Scanner sc = new Scanner(System.in);
             Socket socket = new Socket("localhost", PORT)) {

            socket.setSoTimeout(TIMEOUT);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

            System.out.println("=== ONE BIT ARQ SENDER ===");

            int n;
            do {
                System.out.print("Enter number of frames: ");
                while (!sc.hasNextInt()) {
                    System.out.print("Enter a valid number: ");
                    sc.next();
                }
                n = sc.nextInt();
                if (n <= 0) {
                    System.out.println("Number must be greater than 0.");
                }
            } while (n <= 0);

            int sequence = 0;

            for (int i = 1; i <= n; i++) {
                int data;

                do {
                    System.out.print("Enter data bit for frame "
                            + i + " (0/1): ");
                    while (!sc.hasNextInt()) {
                        System.out.print("Enter only 0 or 1: ");
                        sc.next();
                    }
                    data = sc.nextInt();

                    if (data != 0 && data != 1) {
                        System.out.println("Invalid bit! Enter 0 or 1.");
                    }
                } while (data != 0 && data != 1);

                String frame = "FRAME:" + sequence + ":" + data;
                boolean acknowledged = false;
                int attempts = 0;

                while (!acknowledged) {
                    attempts++;

                    System.out.println("\nSending frame: "
                            + sequence + ":" + data);

                    if (attempts > 1) {
                        System.out.println("Retransmitting frame...");
                    }

                    out.println(frame);
                    System.out.println("Waiting for ACK (10 seconds)...");

                    try {
                        String ack = in.readLine();

                        if (ack == null) {
                            System.out.println("Receiver disconnected.");
                            return;
                        }

                        if (ack.equals("ACK:" + sequence)) {
                            System.out.println("ACK " + sequence
                                    + " received.");
                            System.out.println("Frame " + i
                                    + " delivered successfully.");
                            acknowledged = true;
                        } else {
                            System.out.println("Unexpected response: "
                                    + ack);
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println("TIMEOUT! ACK not received "
                                + "within 10 seconds.");
                        System.out.println("Will retransmit the frame.");
                    }
                }

                sequence = 1 - sequence;
            }

            out.println("EXIT");
            System.out.println("\nAll frames sent successfully.");
            System.out.println("Sender terminated.");

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
            System.out.println("Start Receiver.java first.");
        }
    }
}
