import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Scanner;

public class go_back_server {

    public static void main(String[] args) {

        final int PORT = 5000;
        int expectedFrame = 0;
        Scanner scanner = new Scanner(System.in);

        try {
            DatagramSocket socket = new DatagramSocket(PORT);

            System.out.println("=================================");
            System.out.println("       GO-BACK-N RECEIVER");
            System.out.println("=================================");
            System.out.println("Receiver started on port " + PORT);
            System.out.println("You will be prompted to manually accept/drop frames.");

            byte[] receiveBuffer = new byte[1024];

            while (true) {
                // Receive packet from sender
                DatagramPacket receivePacket = new DatagramPacket(
                        receiveBuffer,
                        receiveBuffer.length
                );

                socket.receive(receivePacket);

                String message = new String(
                        receivePacket.getData(),
                        0,
                        receivePacket.getLength()
                );

                // Check if transmission is finished
                if (message.equals("END")) {
                    System.out.println("\nAll packets received! Transmission ended.");
                    break;
                }

                int frameNumber = Integer.parseInt(message);

                // Prompt user for manual intervention
                System.out.print("\n[!] Received Frame " + frameNumber + ". Do you want to acknowledge it? (y/n): ");
                String userInput = scanner.nextLine().trim().toLowerCase();

                if (userInput.equals("y")) {
                    
                    // If correct frame is received
                    if (frameNumber == expectedFrame) {
                        System.out.println("Receiver: Frame " + frameNumber + " accepted.");

                        // Send ACK
                        String ackMessage = "ACK" + frameNumber;
                        byte[] ackData = ackMessage.getBytes();

                        DatagramPacket ackPacket = new DatagramPacket(
                                ackData,
                                ackData.length,
                                receivePacket.getAddress(),
                                receivePacket.getPort()
                        );

                        socket.send(ackPacket);
                        System.out.println("Receiver: Sent " + ackMessage);

                        expectedFrame++;

                    } else {
                        // Out-of-order frame
                        System.out.println("Receiver: Frame " + frameNumber + " rejected (Expected Frame " + expectedFrame + ")");

                        // Send ACK for last correctly received frame
                        int lastCorrectFrame = expectedFrame - 1;
                        String ackMessage = "ACK" + lastCorrectFrame;
                        byte[] ackData = ackMessage.getBytes();

                        DatagramPacket ackPacket = new DatagramPacket(
                                ackData,
                                ackData.length,
                                receivePacket.getAddress(),
                                receivePacket.getPort()
                        );

                        socket.send(ackPacket);
                        System.out.println("Receiver: Sent duplicate " + ackMessage);
                    }
                } else {
                    // User typed 'n' or anything else - simulate packet drop
                    System.out.println("Receiver: Simulated drop for Frame " + frameNumber + ". No ACK sent.");
                }
            }

            socket.close();
            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}