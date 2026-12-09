
import java.io.*;
import java.net.*;
import java.util.*;

public class Receiver {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(8081);
        System.out.println("Receiver waiting...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        Random rand = new Random();

        String[] start = in.readUTF().split(":");
        int m = Integer.parseInt(start[1]);
        int total = Integer.parseInt(start[2]);

        int space = 1 << m;
        int window = space / 2;

        boolean[] received = new boolean[total + 1];
        int expected = 1;

        while (true) {
            String msg = in.readUTF();

            if (msg.equals("EXIT"))
                break;

            String[] p = msg.split(":");
            int frame = Integer.parseInt(p[1]);
            int seq = Integer.parseInt(p[2]);

            System.out.println("Received Frame " + frame);

            // Simulate frame loss
            if (rand.nextInt(100) < 10) {
                System.out.println("Frame lost!");
                continue;
            }

            if (frame < 1 || frame > total ||
                seq != (frame - 1) % space)
                continue;

            if (frame < expected) {
                System.out.println("Duplicate frame");
            }
            else if (frame >= expected + window) {
                System.out.println("Frame outside window");
                continue;
            }
            else {
                received[frame] = true;

                if (frame == expected) {
                    while (expected <= total && received[expected]) {
                        System.out.println("Frame " + expected + " delivered");
                        expected++;
                    }
                } else {
                    System.out.println("Out-of-order frame buffered");
                }
            }

            // Simulate ACK loss
            if (rand.nextInt(100) < 10) {
                System.out.println("ACK lost!");
                continue;
            }

            out.writeUTF("ACK:" + frame + ":" + seq);
            System.out.println("ACK sent for Frame " + frame);
        }

        System.out.println("Receiver finished.");

        s.close();
        ss.close();
    }
}
