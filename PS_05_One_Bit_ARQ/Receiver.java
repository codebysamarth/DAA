
import java.io.*;
import java.net.*;

public class Receiver {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Waiting for sender...");

        Socket s = ss.accept();

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        StringBuilder binary = new StringBuilder();
        int expected = 0;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            String[] p = msg.split(" ");
            int seq = Integer.parseInt(p[1]);
            String bit = p[2];

            System.out.println("Received FRAME " + seq);

            // Simulate frame loss
            if (Math.random() < 0.2)
                continue;

            if (seq == expected) {
                binary.append(bit);
                expected = 1 - expected;
                System.out.println("Frame accepted");
            } else {
                System.out.println("Duplicate frame");
            }

            // Simulate ACK loss
            if (Math.random() < 0.2)
                continue;

            out.println("ACK " + (1 - expected));
            System.out.println("ACK sent");
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i + 7 < binary.length(); i += 8) {
            int value = Integer.parseInt(
                binary.substring(i, i + 8), 2);
            result.append((char) value);
        }

        System.out.println("Received Binary: " + binary);
        System.out.println("Original Message: " + result);

        s.close();
        ss.close();
    }
}
