// import java.io.DataInputStream;
// import java.io.DataOutputStream;
// import java.net.Socket;
// import java.net.SocketTimeoutException;
// import java.util.Scanner;

// public class go_back_client {

//     public static void main(String[] args) throws Exception {

//         Socket socket = new Socket("localhost", 3333);

//         DataInputStream in = new DataInputStream(socket.getInputStream());

//         DataOutputStream out = new DataOutputStream(socket.getOutputStream());

//         Scanner sc = new Scanner(System.in);

//         System.out.println("GO-BACK-N ARQ");

//         // Enter total number of frames
//         System.out.print("\nEnter number of frames: ");

//         int totalFrames = sc.nextInt();

//         sc.nextLine();

//         // Store messages
//         String[] messages = new String[totalFrames];

//         // Enter message for every frame
//         for (int i = 0; i < totalFrames; i++) {

//             System.out.print(
//                     "Enter message for Frame " + i + ": ");

//             messages[i] = sc.nextLine();
//         }

//         // Window size
//         System.out.print("\nEnter window size: ");

//         int windowSize = sc.nextInt();

//         int base = 0;

//         int nextFrame = 0;

//         while (base < totalFrames) {

//             // Send frames until window becomes full
//             while (nextFrame < totalFrames && nextFrame < base + windowSize) {

//                 System.out.println(
//                         "\nSending Frame "
//                         + nextFrame
//                         + ": "
//                         + messages[nextFrame]
//                 );

//                 out.writeInt(nextFrame);

//                 out.writeUTF(messages[nextFrame]);

//                 out.flush();

//                 nextFrame++;
//             }


//             // Wait for ACK
//             socket.setSoTimeout(5000);


//             try {

//                 int ackFrame =
//                         in.readInt();

//                 String ackMessage =
//                         in.readUTF();


//                 System.out.println(
//                         "ACK received: "
//                         + ackMessage
//                 );


//                 // Move window forward
//                 if (ackFrame >= base) {

//                     base = ackFrame + 1;

//                     System.out.println(
//                             "Window moved. "
//                             + "New base = "
//                             + base
//                     );
//                 }

//             }

//             catch (SocketTimeoutException e) {

//                 System.out.println(
//                         "\nTIMEOUT!"
//                 );

//                 System.out.println(
//                         "ACK not received for Frame "
//                         + base
//                 );

//                 System.out.println(
//                         "Go-Back-N: Retransmitting "
//                         + "from Frame "
//                         + base
//                 );


//                 // Go back to first unacknowledged frame
//                 nextFrame = base;
//             }
//         }


//         // Tell server that transmission is finished
//         out.writeInt(-1);

//         out.flush();


//         System.out.println(
//                 "\nAll "
//                 + totalFrames
//                 + " frames transmitted successfully."
//         );


//         socket.close();
//         sc.close();
//     }
// }


import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Scanner;

public class go_back_client {

    public static void main(String[] args) {

        final String RECEIVER_IP = "localhost";
        final int RECEIVER_PORT = 5000;

        final int TOTAL_FRAMES = 10;
        
        // Use Scanner to get sequence bits from user
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the number of bits for the sequence number (m): ");
        int m = scanner.nextInt();
        
        // Calculate Window Size: 2^m - 1
        final int WINDOW_SIZE = (int) Math.pow(2, m) - 1;

        int base = 0;
        int nextFrame = 0;

        try {
            DatagramSocket socket = new DatagramSocket();
            InetAddress receiverAddress = InetAddress.getByName(RECEIVER_IP);

            // Timeout increased to 15 seconds to allow for manual ACK typing
            socket.setSoTimeout(15000);

            System.out.println("\n=================================");
            System.out.println("       GO-BACK-N SENDER");
            System.out.println("=================================");
            System.out.println("Total Frames: " + TOTAL_FRAMES);
            System.out.println("Sequence Bits (m): " + m);
            System.out.println("Calculated Window Size: " + WINDOW_SIZE);
            System.out.println("Timeout: 15 seconds");
            System.out.println("=================================\n");

            while (base < TOTAL_FRAMES) {

                // Send frames inside window
                while (nextFrame < base + WINDOW_SIZE && nextFrame < TOTAL_FRAMES) {
                    String frame = String.valueOf(nextFrame);
                    byte[] sendData = frame.getBytes();

                    DatagramPacket sendPacket = new DatagramPacket(
                            sendData,
                            sendData.length,
                            receiverAddress,
                            RECEIVER_PORT
                    );

                    socket.send(sendPacket);
                    System.out.println("Sender: Sent Frame " + nextFrame);
                    nextFrame++;
                }

                try {
                    byte[] receiveBuffer = new byte[1024];
                    DatagramPacket ackPacket = new DatagramPacket(
                            receiveBuffer,
                            receiveBuffer.length
                    );

                    // Receive ACK
                    socket.receive(ackPacket);

                    String ackMessage = new String(
                            ackPacket.getData(),
                            0,
                            ackPacket.getLength()
                    );

                    System.out.println("\nSender: Received " + ackMessage);

                    // Extract frame number
                    int ackNumber = Integer.parseInt(ackMessage.substring(3).trim());

                    // Move window
                    if (ackNumber >= base) {
                        base = ackNumber + 1;
                        System.out.println("Sender: Window moved to " + base);
                    }

                } catch (SocketTimeoutException e) {
                    System.out.println("\n***** TIMEOUT OCCURRED *****");
                    System.out.println("Go-Back-N: Resending frames " + base + " to " + (nextFrame - 1));
                    
                    // Go back to base
                    nextFrame = base;
                }
            }

            // Send END message
            String endMessage = "END";
            byte[] endData = endMessage.getBytes();

            DatagramPacket endPacket = new DatagramPacket(
                    endData,
                    endData.length,
                    receiverAddress,
                    RECEIVER_PORT
            );

            socket.send(endPacket);

            System.out.println("\n=================================");
            System.out.println("All Frames Sent Successfully!");
            System.out.println("=================================");

            socket.close();
            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}