
import java.io.*;
import java.net.*;
import java.util.*;

public class Sender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter message: ");
        String msg = sc.nextLine();

        String binary = "";
        for (char c : msg.toCharArray())
            binary += String.format("%8s",
                Integer.toBinaryString(c)).replace(' ', '0');

        System.out.println("Binary: " + binary);

        Socket s = new Socket("localhost", 5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        s.setSoTimeout(3000);

        int seq = 0;

        for (int i = 0; i < binary.length(); i++) {
            String bit = "" + binary.charAt(i);

            System.out.println("\nNext bit: " + bit);
            System.out.print("Type send: ");
            if (!sc.nextLine().equalsIgnoreCase("send")) {
                i--;
                continue;
            }

            while (true) {
                out.println("FRAME " + seq + " " + bit);
                System.out.println("Sent FRAME " + seq);

                try {
                    String ack = in.readLine();

                    if (ack.equals("ACK " + seq)) {
                        System.out.println(ack + " received");
                        seq = 1 - seq;
                        break;
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("Timeout! Resending...");
                }
            }
        }

        out.println("END");
        System.out.println("Transmission completed.");

        s.close();
    }
}
