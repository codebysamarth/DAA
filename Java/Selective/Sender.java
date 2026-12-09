import java.net.*;
import java.util.*;

public class Sender {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of frames: ");
        int totalFrames = sc.nextInt();
 
        System.out.print("Enter number of sequence bits: ");
        int bits = sc.nextInt();

        int sequenceCount = (int) Math.pow(2, bits);

        // Selective Repeat window size
        int windowSize = sequenceCount / 2;

        DatagramSocket socket = new DatagramSocket();

        InetAddress address = InetAddress.getByName("localhost");

        int base = 0;

        System.out.println("\n================================");
        System.out.println("      Selective Repeat Sender");
        System.out.println("================================");
        System.out.println("Window Size = " + windowSize);
        System.out.println("Timeout = 5 seconds");
        System.out.println("================================");

        while (base < totalFrames) {

            int end = Math.min(base + windowSize, totalFrames);

            boolean[] acked = new boolean[totalFrames];

            System.out.println(
                    "\nSending window: " + base + " to " + (end - 1)
            );

            // Send frames
            for (int i = base; i < end; i++) {

                int seq = i % sequenceCount;

                String message = "FRAME," + i + "," + seq;

                byte[] data = message.getBytes();

                DatagramPacket packet =
                        new DatagramPacket(
                                data,
                                data.length,
                                address,
                                5000
                        );

                socket.send(packet);

                System.out.println(
                        "Frame " + i + " (Seq " + seq + ") sent"
                );
            }

            int acknowledged = 0;
            long startTime = System.currentTimeMillis();

            while (acknowledged < end - base) {

                try {

                    socket.setSoTimeout(500);

                    byte[] buffer = new byte[1024];

                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String response =
                            new String(
                                    packet.getData(),
                                    0,
                                    packet.getLength()
                            );

                    String[] parts = response.split(",");

                    if (parts[0].equals("ACK")) {

                        int frame = Integer.parseInt(parts[1]);

                        if (frame >= base &&
                                frame < end &&
                                !acked[frame]) {

                            acked[frame] = true;

                            acknowledged++;

                            System.out.println(
                                    "ACK" + frame + " received"
                            );
                        }
                    }

                    else if (parts[0].equals("NAK")) {

                        int frame = Integer.parseInt(parts[1]);

                        if (frame >= base && frame < end) {

                            int seq = frame % sequenceCount;

                            String message =
                                    "FRAME," + frame + "," + seq;

                            byte[] data = message.getBytes();

                            DatagramPacket resend =
                                    new DatagramPacket(
                                            data,
                                            data.length,
                                            address,
                                            5000
                                    );

                            socket.send(resend);

                            System.out.println(
                                    "NAK" + frame + " received"
                            );

                            System.out.println(
                                    "Retransmitting only Frame " + frame
                            );
                        }
                    }

                } catch (SocketTimeoutException e) {

                    long elapsed =
                            System.currentTimeMillis() - startTime;

                    if (elapsed >= 5000) {

                        System.out.println("Timeout!");

                        // Selective Repeat:
                        // retransmit ONLY unacknowledged frames

                        for (int i = base; i < end; i++) {

                            if (!acked[i]) {

                                int seq = i % sequenceCount;

                                String message =
                                        "FRAME," + i + "," + seq;

                                byte[] data = message.getBytes();

                                DatagramPacket resend =
                                        new DatagramPacket(
                                                data,
                                                data.length,
                                                address,
                                                5000
                                        );

                                socket.send(resend);

                                System.out.println(
                                        "Retransmitting Frame " + i
                                );
                            }
                        }

                        startTime = System.currentTimeMillis();
                    }
                }
            }

            base = end;
        }

        String message = "END";

        byte[] data = message.getBytes();

        DatagramPacket endPacket =
                new DatagramPacket(
                        data,
                        data.length,
                        address,
                        5000
                );

        socket.send(endPacket);

        System.out.println(
                "\nAll frames transmitted successfully."
        );

        socket.close();
        sc.close();
    }
}
