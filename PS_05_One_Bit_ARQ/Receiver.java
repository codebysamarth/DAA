import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Receiver {
    static boolean ask(Scanner sc, String question) {
        while (true) {
            System.out.print(question);
            String ans = sc.nextLine();

            if (ans.equalsIgnoreCase("yes")) return true;
            if (ans.equalsIgnoreCase("no")) return false;

            System.out.println("Enter yes or no.");
        }
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        Scanner sc = new Scanner(System.in);

        System.out.println("1-Bit ARQ Receiver Waiting...");

        Socket s = ss.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        int expectedBit = 0;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            String[] p = msg.split(":", 4);

            if (p.length != 4 || !p[0].equals("ARQ") ||
                !p[1].equals("FRAME")) {
                System.out.println("Invalid frame.");
                continue;
            }

            int bit = Integer.parseInt(p[2]);
            String data = p[3];

            System.out.println("\nReceived: " + data);
            System.out.println("Sequence Bit: " + bit);

            // Manually simulate data frame loss
            if (ask(sc, "Simulate packet loss? (yes/no): ")) {
                System.out.println("Frame lost! No ACK sent.");
                continue;
            }

            if (bit == expectedBit) {
                System.out.println("New frame accepted: " + data);

                expectedBit = 1 - expectedBit;
            } else {
                System.out.println("Duplicate frame detected.");
                System.out.println("Data discarded.");
            }

            // Manually control ACK transmission
            if (ask(sc, "Do you want to send ACK? (yes/no): ")) {
                out.println("ARQ:ACK:" + bit);
                System.out.println("ACK " + bit + " sent.");
            } else {
                System.out.println("ACK lost! Not sending ACK.");
            }
        }

        System.out.println("Communication ended.");
        s.close();
        ss.close();
    }
}
