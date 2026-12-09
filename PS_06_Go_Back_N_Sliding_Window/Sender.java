
import java.io.*;
import java.net.*;
import java.util.*;

public class Sender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter sequence bits: ");
        int m = sc.nextInt();

        int space = 1 << m;
        int window = space - 1;

        System.out.println("Sequence Space: " + space);
        System.out.println("Window Size: " + window);

        System.out.print("Enter total frames: ");
        int total = sc.nextInt();

        Socket s = new Socket("localhost", 8080);
        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        out.writeUTF("START:" + m + ":" + total);

        int base = 1, next = 1;
        long timer = 0;

        while (base <= total) {

            // Send frames within window
            while (next <= total && next < base + window) {
                int seq = (next - 1) % space;

                out.writeUTF("FRAME:" + next + ":" + seq);
                System.out.println("Sent Frame " + next);

                if (base == next)
                    timer = System.currentTimeMillis();

                next++;
            }

            // Check ACK
            if (in.available() > 0) {
                String ack = in.readUTF();
                int a = Integer.parseInt(ack.split(":")[1]);

                System.out.println("ACK received: " + a);

                if (a >= base && a < next) {
                    base = a + 1;
                    timer = System.currentTimeMillis();
                }
            }

            // Timeout
            else if (next > base &&
                System.currentTimeMillis() - timer > 2000) {

                System.out.println("Timeout! Retransmitting...");
                next = base;
                timer = System.currentTimeMillis();
            }

            else {
                Thread.sleep(10);
            }
        }

        out.writeUTF("EXIT");
        System.out.println("All frames acknowledged!");

        s.close();
    }
}
