
import java.io.*;
import java.net.*;
import java.util.*;

public class Sender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter sequence bits: ");
        int m = sc.nextInt();

        int space = 1 << m;
        int window = space / 2;

        System.out.println("Sequence Space: " + space);
        System.out.println("Window Size: " + window);

        System.out.print("Enter total frames: ");
        int total = sc.nextInt();

        Socket s = new Socket("localhost", 8081);
        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        int timeout = 2000;
        long[] timer = new long[total + 1];
        boolean[] acked = new boolean[total + 1];

        out.writeUTF("START:" + m + ":" + total);

        int base = 1, next = 1;

        while (base <= total) {

            // Send frames within window
            while (next <= total && next < base + window) {
                int seq = (next - 1) % space;

                out.writeUTF("FRAME:" + next + ":" + seq);
                System.out.println("Sent Frame " + next);

                timer[next] = System.currentTimeMillis();
                next++;
            }

            // Find nearest timeout
            long wait = timeout;
            long now = System.currentTimeMillis();

            for (int i = base; i < next; i++) {
                if (!acked[i])
                    wait = Math.min(wait,
                        Math.max(1, timeout - (now - timer[i])));
            }

            s.setSoTimeout((int) wait);

            try {
                String[] a = in.readUTF().split(":");

                int frame = Integer.parseInt(a[1]);
                int seq = Integer.parseInt(a[2]);

                if (frame >= base && frame < next &&
                    seq == (frame - 1) % space) {

                    acked[frame] = true;
                    System.out.println("ACK received for Frame " + frame);

                    while (base <= total && acked[base])
                        base++;
                }

            } catch (SocketTimeoutException e) {

                now = System.currentTimeMillis();

                // Retransmit only unacknowledged frames
                for (int i = base; i < next; i++) {
                    if (!acked[i] && now - timer[i] >= timeout) {
                        int seq = (i - 1) % space;

                        System.out.println("Retransmitting Frame " + i);
                        out.writeUTF("FRAME:" + i + ":" + seq);

                        timer[i] = System.currentTimeMillis();
                    }
                }
            }
        }

        out.writeUTF("EXIT");
        System.out.println("All frames acknowledged!");

        s.close();
    }
}
