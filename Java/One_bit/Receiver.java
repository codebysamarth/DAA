import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Receiver {
    public static void main(String[] args) {
        final int PORT = 5000;

        try (ServerSocket server = new ServerSocket(PORT);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("=== ONE BIT ARQ RECEIVER ===");
            System.out.println("Waiting for sender on port " + PORT);

            try (Socket socket = server.accept();
                 BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(
                     socket.getOutputStream(), true)) { 

                System.out.println("Sender connected successfully.");

                String message;
                int expectedSequence = 0;

                while ((message = in.readLine()) != null) {
                    if (message.equals("EXIT")) {
                        System.out.println("Sender finished transmission.");
                        break;
                    }

                    String[] parts = message.split(":");

                    if (parts.length != 3 ||
                        !parts[0].equals("FRAME")) {
                        System.out.println("Invalid frame received.");
                        continue;
                    }

                    int sequence;
                    int data;

                    try {
                        sequence = Integer.parseInt(parts[1]);
                        data = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid frame values.");
                        continue;
                    }

                    if ((sequence != 0 && sequence != 1) ||
                        (data != 0 && data != 1)) {
                        System.out.println("Invalid frame values.");
                        continue;
                    }

                    System.out.println("\nFrame received: "
                            + sequence + ":" + data);
                    System.out.println("Data bit: " + data);

                    System.out.print(
                        "Was the frame received correctly? (y/n): ");
                    String answer = sc.nextLine().trim();

                    while (!answer.equalsIgnoreCase("y") &&
                           !answer.equalsIgnoreCase("n")) {
                        System.out.print("Enter only y or n: ");
                        answer = sc.nextLine().trim();
                    }

                    if (answer.equalsIgnoreCase("y")) {
                        if (sequence == expectedSequence) {
                            System.out.println("Frame accepted.");
                            out.println("ACK:" + sequence);
                            System.out.println("ACK sent: ACK:" + sequence);

                            expectedSequence = 1 - expectedSequence;
                        } else {
                            // Duplicate frame: acknowledge it again.
                            int previousSequence = 1 - expectedSequence;
                            System.out.println("Duplicate frame detected.");
                            out.println("ACK:" + previousSequence);
                            System.out.println("ACK resent: ACK:"
                                    + previousSequence);
                        }
                    } else {
                        System.out.println("Frame rejected.");
                        System.out.println("No ACK sent.");
                        System.out.println(
                            "Sender will timeout if no ACK arrives.");
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Receiver error: " + e.getMessage());
        }
    }
}
