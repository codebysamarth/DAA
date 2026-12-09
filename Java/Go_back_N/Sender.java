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

        // Go-Back-N window size
        int windowSize = sequenceCount - 1;

        DatagramSocket socket = new DatagramSocket();

        InetAddress address = InetAddress.getByName("localhost");

        int base = 0;

        System.out.println("\n================================");
        System.out.println("       Go-Back-N Sender");
        System.out.println("================================");
        System.out.println("Window Size = " + windowSize);
        System.out.println("Timeout = 5 seconds");
        System.out.println("================================");

        while (base < totalFrames) {

            int end = Math.min(base + windowSize, totalFrames);

            System.out.println(
                    "\nSending window: " + base + " to " + (end - 1)
            );

            // Send all frames in window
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

            long startTime = System.currentTimeMillis();

            while (base < end) {

                try {

                    socket.setSoTimeout(500);

                    byte[] buffer = new byte[1024];

                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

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

                        if (frame >= base && frame < end) {

                            base = frame + 1;

                            System.out.println(
                                    "ACK" + frame + " received"
                            );
                        }
                    }

                    else if (parts[0].equals("NAK")) {

                        int frame = Integer.parseInt(parts[1]);

                        if (frame >= base && frame < end) {

                            System.out.println(
                                    "NAK" + frame + " received"
                            );

                            System.out.println(
                                    "Go-Back-N: Retransmitting from Frame "
                                    + base
                            );

                            // Retransmit frame and all subsequent frames
                            for (int i = base; i < end; i++) {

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

                            startTime = System.currentTimeMillis();
                        }
                    }

                } catch (SocketTimeoutException e) {

                    long elapsed =
                            System.currentTimeMillis() - startTime;

                    if (elapsed >= 5000) {

                        System.out.println("\nTimeout!");

                        System.out.println(
                                "Retransmitting from Frame " + base
                        );

                        // Retransmit all unacknowledged frames
                        for (int i = base; i < end; i++) {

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

                        startTime = System.currentTimeMillis();
                    }
                }
            }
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
