import java.net.*;
import java.util.*;

public class Receiver {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);

        Scanner sc = new Scanner(System.in);

        int expectedFrame = 0;

        System.out.println("================================");
        System.out.println("     Selective Repeat Receiver");
        System.out.println("================================");
        System.out.println("Receiver started...\n");

        while (true) {

            byte[] buffer = new byte[1024];

            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String message =
                    new String(
                            packet.getData(),
                            0,
                            packet.getLength()
                    );

            if (message.equals("END")) {

                System.out.println("\nAll frames received.");
                break;
            }

            String[] parts = message.split(",");

            int frame = Integer.parseInt(parts[1]);
            int seq = Integer.parseInt(parts[2]);

            System.out.println(
                    "\nFrame " + frame +
                    " (Seq " + seq + ") received"
            );

            System.out.print("Correct? (y/n): ");

            String answer = sc.next();

            InetAddress senderAddress = packet.getAddress();

            int senderPort = packet.getPort();

            if (answer.equalsIgnoreCase("y")) {

                String ack = "ACK," + frame;

                byte[] data = ack.getBytes();

                DatagramPacket ackPacket =
                        new DatagramPacket(
                                data,
                                data.length,
                                senderAddress,
                                senderPort
                        );

                socket.send(ackPacket);

                System.out.println("ACK" + frame);

            } else {

                String nak = "NAK," + frame;

                byte[] data = nak.getBytes();

                DatagramPacket nakPacket =
                        new DatagramPacket(
                                data,
                                data.length,
                                senderAddress,
                                senderPort
                        );

                socket.send(nakPacket);

                System.out.println(
                        "Frame " + frame + " lost/corrupted"
                );

                System.out.println("NAK" + frame);
            }
        }
 
        socket.close();
        sc.close();

        System.out.println("Receiver finished.");
    }
}
