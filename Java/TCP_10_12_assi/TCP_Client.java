import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class TCP_Client {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("===== FILE TRANSFER MENU =====");
        System.out.println("1. Send Video File");
        System.out.println("2. Send Audio File");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice != 1 && choice != 2) {
            System.out.println("Invalid choice!");
            sc.close();
            return;
        }

        String fileType = (choice == 1) ? "video" : "audio";

        System.out.print("Enter the complete path of the " + fileType + " file: ");
        String filePath = sc.nextLine().trim();
        filePath = filePath.replace("\"", "");

        Path path = Paths.get(filePath);

        if (!Files.isRegularFile(path)) {
            System.out.println("File not found!");
            sc.close();
            return;
        }

        String fileName = path.getFileName().toString().toLowerCase();

        if (choice == 1 && !(fileName.endsWith(".mp4") || fileName.endsWith(".avi") || fileName.endsWith(".mkv") || fileName.endsWith(".mov"))) {
            System.out.println("Please select a video file.");
            sc.close();
            return;
        }

        if (choice == 2 && !(fileName.endsWith(".mp3") || fileName.endsWith(".wav") || fileName.endsWith(".aac") || fileName.endsWith(".m4a"))) {
            System.out.println("Please select an audio file.");
            sc.close();
            return;
        }

        try (Socket socket = new Socket("127.0.0.1", 5000);
             DataOutputStream out = new DataOutputStream(
                     new BufferedOutputStream(socket.getOutputStream()));
             FileInputStream in = new FileInputStream(path.toFile())) {
 
            long fileSize = Files.size(path);

            out.writeUTF(path.getFileName().toString());
            out.writeLong(fileSize);

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            out.flush();

            System.out.println("\nFile transferred successfully!");
            System.out.println("Type: " + fileType);
            System.out.println("File: " + path.getFileName());
            System.out.println("Size: " + fileSize + " bytes");

        } catch (IOException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }

        sc.close();
    }
}







