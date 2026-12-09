import java.io.*;
import java.net.*;

public class TCPServer {

    public static void main(String[] args) throws IOException {

        try (ServerSocket ss = new ServerSocket(3333)) {

            System.out.println("Server started...");
            System.out.println("Waiting for client...");

            try (Socket s = ss.accept();
                 DataInputStream in = new DataInputStream(
                         new BufferedInputStream(s.getInputStream()));
                 DataOutputStream out = new DataOutputStream(
                         new BufferedOutputStream(s.getOutputStream()))) {

                System.out.println("Client connected.");

                while (true) {
                    int choice;

                    try {
                        choice = in.readInt();
                    } catch (EOFException e) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    // 1. Say Hello
                    if (choice == 1) {

                        String name = in.readUTF();

                        System.out.println("Client says: Hello " + name);

                        out.writeUTF("Hello " + name + "!");
                        out.flush();
                    }

                    // 2. File Transfer
                    else if (choice == 2) {

                        String fileName = in.readUTF();
                        long fileSize = in.readLong();

                        if (fileSize < 0) {
                            out.writeUTF("Invalid file size.");
                            out.flush();
                            continue;
                        }

                        // Prevent saving files outside the server directory
                        fileName = new File(fileName).getName();

                        File receivedFile = new File("received_" + fileName);

                        boolean success = false;

                        try (FileOutputStream fos = new FileOutputStream(receivedFile)) {

                            byte[] buffer = new byte[4096];
                            long remaining = fileSize;

                            while (remaining > 0) {
                                int length = (int) Math.min(buffer.length, remaining);

                                in.readFully(buffer, 0, length);
                                fos.write(buffer, 0, length);

                                remaining -= length;
                            }

                            success = true;

                        } catch (IOException e) {
                            System.out.println(
                                    "File transfer failed: " + e.getMessage());
                        }

                        if (success) {
                            System.out.println("File received: " + fileName);
                            out.writeUTF("File received successfully: " + receivedFile.getAbsolutePath());
                        } 
                        else {
                            out.writeUTF("File transfer failed.");
                        }

                        out.flush();
                    }

                    // 3. Exit
                    else if (choice == 3) {
                        out.writeUTF("Connection closed.");
                        out.flush();

                        System.out.println("Client disconnected.");
                        break;
                    }

                    else {
                        out.writeUTF("Invalid choice.");
                        out.flush();
                    }
                }
            }
        }

        System.out.println("Server stopped.");
    }
}



