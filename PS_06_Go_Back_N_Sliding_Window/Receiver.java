
import java.io.*;
import java.net.*;
import java.util.*;

public class Receiver {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(8080);
        System.out.println("Receiver waiting...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        Random rand = new Random();

        String[] start = in.readUTF().split(":");
        int m = Integer.parseInt(start[1]);
        int total = Integer.parseInt(start[2]);

        int space = 1 << m;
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
            if (rand.nextInt(100) < 30) {
                System.out.println("Frame lost!");
                continue;
            }

            int expectedSeq = (expected - 1) % space;

            if (frame == expected && seq == expectedSeq) {
                System.out.println("Frame accepted");
                expected++;
            } else {
                System.out.println("Frame discarded");
            }

            // Simulate ACK loss
            if (rand.nextInt(100) < 30) {
                System.out.println("ACK lost!");
                continue;
            }

            out.writeUTF("ACK:" + (expected - 1));
            System.out.println("ACK sent: " + (expected - 1));
        }

        System.out.println("Receiver finished.");

        s.close();
        ss.close();
    }
}
