// import java.io.DataInputStream;
// import java.io.DataOutputStream;
// import java.net.ServerSocket;
// import java.net.Socket;
// import java.util.Random;

// public class ServerGBN {

//     public static void main(String[] args) throws Exception {

//         ServerSocket serverSocket = new ServerSocket(3333);

//         System.out.println("Server started...");
//         System.out.println("Waiting for client...");

//         Socket socket = serverSocket.accept();

//         System.out.println("Client connected!");

//         DataInputStream in =
//                 new DataInputStream(socket.getInputStream());

//         DataOutputStream out =
//                 new DataOutputStream(socket.getOutputStream());

//         Random random = new Random();

//         while (true) {
//             // Receive frame number
//             int frameNumber = in.readInt();

//             // -1 means client is finished
//             if (frameNumber == -1) {
//                 System.out.println("All frames completed.");
//                 break;
//             }

//             // Receive message
//             String message = in.readUTF();

//             System.out.println("\nReceived Frame " + frameNumber);

//             System.out.println("Message: " + message);

//             // Random frame loss
//             int loss = random.nextInt(2);

//             if (loss == 0) {

//                 System.out.println(
//                         "Frame " + frameNumber + " LOST!");

//                 System.out.println(
//                         "No ACK sent."
//                 );

//                 continue;
//             }


//             // Frame received
//             System.out.println(
//                     "yes, Frame " + frameNumber + " received successfully."
//             );

//             // Send ACK
//             out.writeInt(frameNumber);

//             out.writeUTF(
//                     "ACK: Frame "
//                     + frameNumber
//                     + " received successfully"
//             );

//             out.flush();

//             System.out.println(
//                     "ACK sent for Frame "
//                     + frameNumber
//             );
//         }

//         socket.close();
//         serverSocket.close();
//     }
// }

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerGBN {

    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(3333);

        System.out.println("Server started...");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected!");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());


        // Receive frame number which client wants to lose
        int lostFrame = in.readInt();

        System.out.println(
                "Client selected Frame " + lostFrame + " for loss."
        );


        // To lose the selected frame only once
        boolean frameLost = false;


        while (true) {

            int frameNumber = in.readInt();


            // -1 means all frames are completed
            if (frameNumber == -1) {
                System.out.println("All frames completed.");
                break;
            }


            String message = in.readUTF();


            // Check whether this is the selected frame
            if (frameNumber == lostFrame && !frameLost) {

                // Lose the frame
                System.out.println(
                        "Frame " + frameNumber + " LOST!"
                );

                // Do NOT send ACK
                frameLost = true;

                continue;
            }


            // Frame received successfully

            String successMessage =
                    "Yes, Frame " + frameNumber +
                    " received successfully.";


            // Send success message to CLIENT
            out.writeInt(frameNumber);
            out.writeUTF(successMessage);
            out.flush();


            System.out.println(
                    "ACK sent for Frame " + frameNumber
            );
        }


        socket.close();
        serverSocket.close();
    }
}