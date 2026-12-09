
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender{
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        Socket s = new Socket("127.0.0.1", 5000);

        // Wait for ACK for maximum 5 seconds
        s.setSoTimeout(5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        int bit = 0;

        while (true) {
            System.out.print("\nEnter data (END to stop): ");
            String data = sc.nextLine();

            if (data.equalsIgnoreCase("END"))
                break;

            boolean acknowledged = false;

            while (!acknowledged) {
                String frame = "ARQ:FRAME:" + bit + ":" + data;

                System.out.println("\nSending: " + data);
                System.out.println("Sequence Bit: " + bit);

                out.println(frame);

                try {
                    System.out.println("Waiting for ACK...");

                    String ack = in.readLine();

                    if (ack != null &&
                        ack.equals("ARQ:ACK:" + bit)) {

                        System.out.println("ACK received: " + bit);
                        System.out.println("Frame delivered successfully.");

                        acknowledged = true;
                    }

                } catch (SocketTimeoutException e) {
                    System.out.println("TIMEOUT!");
                    System.out.println("ACK not received in 5 seconds.");
                    System.out.println("Retransmitting same frame...");
                }
            }

            // Toggle bit only after receiving correct ACK
            bit = 1 - bit;
        }

        out.println("END");

        System.out.println("Transmission completed.");

        s.close();
        sc.close();
    }
}
