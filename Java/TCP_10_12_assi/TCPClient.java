import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPClient {

    public static void main(String[] args) throws IOException {

        Scanner sc = new Scanner(System.in);

        // Use localhost when running both programs
        // on the same computer.
        try (Socket s = new Socket("localhost", 3333);
             DataInputStream in = new DataInputStream(
                     new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(
                     new BufferedOutputStream(s.getOutputStream()))) {

            System.out.println("Connected to server.");

            while (true) {

                System.out.println("\n----- MENU -----");
                System.out.println("1. Say Hello");
                System.out.println("2. File Transfer");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                String input = sc.nextLine().trim();
                int choice;

                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Enter a valid number.");
                    continue;
                }

                File file = null;

                if (choice == 2) {
                    System.out.print("Enter file path: ");
                    String path = sc.nextLine().trim();

                    file = new File(path);

                    if (!file.isFile() || !file.canRead()) {
                        System.out.println(
                                "File not found or cannot be read.");
                        continue;
                    }
                }

                if (choice < 1 || choice > 3) {
                    System.out.println("Invalid choice.");
                    continue;
                }

                out.writeInt(choice);
                out.flush();

                if (choice == 1) {

                    System.out.print("Enter your name: ");
                    String name = sc.nextLine();

                    out.writeUTF(name);
                    out.flush();

                    System.out.println("Server: " + in.readUTF());
                }

                else if (choice == 2) {

                    out.writeUTF(file.getName());
                    out.writeLong(file.length());

                    byte[] buffer = new byte[4096];

                    try (FileInputStream fis = new FileInputStream(file)) {

                        int read;

                        while ((read = fis.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }

                        out.flush();
                    }

                    System.out.println("File data sent. Waiting for confirmation...");
                    System.out.println("Server: " + in.readUTF());
                }

                else if (choice == 3) {

                    System.out.println("Server: " + in.readUTF());
                    System.out.println("Exiting...");
                    break;
                }
            }
        } 
        catch (ConnectException e) {
            System.out.println("Cannot connect. Start the server first.");
        } 
        finally {
            sc.close();
        }
    }
}










