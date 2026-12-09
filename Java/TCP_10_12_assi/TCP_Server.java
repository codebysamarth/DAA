import java.io.*;
import java.net.*;

public class TCP_Server {

    public static void main(String[] args) {
        int port = 5000;

        try (ServerSocket server = new ServerSocket(port)) {

            System.out.println("===== FILE RECEIVER =====");
            System.out.println("Waiting for a file...");

            try (Socket socket = server.accept();
                DataInputStream in = new DataInputStream(
                   new BufferedInputStream(socket.getInputStream()))) {

                String fileName = new File(in.readUTF()).getName();
                long fileSize = in.readLong();

                if (fileSize < 0) {
                    throw new IOException("Invalid file size");
                }

                File outputFile = new File("received_" + fileName);

                try (FileOutputStream out =
                             new FileOutputStream(outputFile)) {

                    byte[] buffer = new byte[8192];
                    long remaining = fileSize;

                    while (remaining > 0) {

                        int count = in.read(buffer, 0,
                                (int) Math.min(
                                        buffer.length, remaining));

                        if (count == -1) {
                            throw new EOFException(
                                    "Transfer interrupted");
                        }

                        out.write(buffer, 0, count);
                        remaining -= count;
                    }
                }

                System.out.println("\nFile received successfully!");

                System.out.println("Saved at: " + outputFile.getAbsolutePath());

                System.out.println("Size: " + fileSize + " bytes");
            }

        } catch (IOException e) {
            System.out.println("Receiver error: " + e.getMessage());
        }
    }
}
