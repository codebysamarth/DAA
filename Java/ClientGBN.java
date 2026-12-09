// import java.io.DataInputStream;
// import java.io.DataOutputStream;
// import java.net.Socket;
// import java.net.SocketTimeoutException;
// import java.util.Scanner;

// public class ClientGBN {

//     public static void main(String[] args) throws Exception {

//         Socket socket =
//                 new Socket("localhost", 3333);

//         DataInputStream in =
//                 new DataInputStream(socket.getInputStream());

//         DataOutputStream out =
//                 new DataOutputStream(socket.getOutputStream());

//         Scanner sc = new Scanner(System.in);


//         System.out.println("1-BIT ARQ (STOP-AND-WAIT ARQ)");

//         // Enter number of frames
//         System.out.print("\nEnter number of frames: ");

//         int totalFrames = sc.nextInt();

//         sc.nextLine();


//         int frameNumber = 0;


//         while (frameNumber < totalFrames) {

//             System.out.print(
//                     "\nEnter message for Frame "
//                     + frameNumber + ": "
//             );

//             String message = sc.nextLine();


//             boolean acknowledged = false;


//             // Continue until ACK is received
//             while (!acknowledged) {

//                 System.out.println(
//                         "\nSending Frame "
//                         + frameNumber
//                         + ": "
//                         + message
//                 );


//                 // Send frame number
//                 out.writeInt(frameNumber);


//                 // Send message
//                 out.writeUTF(message);

//                 out.flush();


//                 // Timer = 5 seconds
//                 socket.setSoTimeout(5000);


//                 try {

//                     // Wait for ACK
//                     int ackFrame =
//                             in.readInt();

//                     String ackMessage =
//                             in.readUTF();


//                     if (ackFrame == frameNumber) {

//                         System.out.println(
//                                 "ACK received: "
//                                 + ackMessage
//                         );

//                         System.out.println(
//                                 "Transmission successful."
//                         );

//                         acknowledged = true;
//                     }

//                 }

//                 catch (SocketTimeoutException e) {

//                     System.out.println(
//                             "\nTIMEOUT!"
//                     );

//                     System.out.println(
//                             "ACK not received within 5 seconds."
//                     );

//                     System.out.println(
//                             "Frame "
//                             + frameNumber
//                             + " is considered LOST."
//                     );

//                     System.out.println(
//                             "Retransmitting Frame "
//                             + frameNumber
//                     );
//                 }
//             }


//             // Move to next frame
//             frameNumber++;
//         }


//         // Tell server that all frames are finished
//         out.writeInt(-1);
//         out.flush();


//         System.out.println(
//                 "\nAll " + totalFrames
//                 + " frames transmitted successfully."
//         );


//         socket.close();
//         sc.close();
//     }
// }






import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Scanner;

public class ClientGBN {

    public static void main(String[] args) throws Exception {

        Socket socket =
                new Socket("localhost", 3333);

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        Scanner sc = new Scanner(System.in);


        System.out.println("1-BIT ARQ (STOP-AND-WAIT ARQ)");


        // Number of frames
        System.out.print("\nEnter number of frames: ");

        int totalFrames = sc.nextInt();

        sc.nextLine();


        // Client decides which frame to lose
        System.out.print(
                "Enter frame number to lose: "
        );

        int lostFrame = sc.nextInt();

        sc.nextLine();


        // Send selected lost frame to server
        out.writeInt(lostFrame);
        out.flush();


        int frameNumber = 0;


        while (frameNumber < totalFrames) {

            // Enter message
            System.out.print(
                    "\nEnter message for Frame "
                    + frameNumber + ": "
            );

            String message = sc.nextLine();


            boolean acknowledged = false;


            // Continue until ACK is received
            while (!acknowledged) {

                System.out.println(
                        "\nSending Frame "
                        + frameNumber
                        + ": "
                        + message
                );


                // Send frame number
                out.writeInt(frameNumber);

                // Send message
                out.writeUTF(message);

                out.flush();


                // Wait maximum 5 seconds for ACK
                socket.setSoTimeout(5000);


                try {

                    // Receive ACK frame number
                    int ackFrame =
                            in.readInt();

                    // Receive message from SERVER
                    String serverMessage =
                            in.readUTF();


                    if (ackFrame == frameNumber) {

                        // SERVER MESSAGE DISPLAYED ON CLIENT
                        System.out.println(
                                "Server: " + serverMessage
                        );

                        System.out.println(
                                "Transmission successful."
                        );

                        acknowledged = true;
                    }

                }
                catch (SocketTimeoutException e) {

                    System.out.println(
                            "\nTIMEOUT!"
                    );

                    System.out.println(
                            "ACK not received within 5 seconds."
                    );

                    System.out.println(
                            "Frame "
                            + frameNumber
                            + " is considered LOST."
                    );

                    System.out.println(
                            "Retransmitting Frame "
                            + frameNumber
                    );
                }
            }


            // Go to next frame
            frameNumber++;
        }


        // Tell server all frames are completed
        out.writeInt(-1);
        out.flush();


        System.out.println(
                "\nAll "
                + totalFrames
                + " frames transmitted successfully."
        );


        socket.close();
        sc.close();
    }
}               