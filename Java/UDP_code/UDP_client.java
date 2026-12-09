import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDP_client {

    public static void main(String[] args) {

        final int PORT = 5000;
        final int BUFFER_SIZE = 60000;

        try {
            Scanner sc = new Scanner(System.in);

            DatagramSocket socket = new DatagramSocket();

            InetAddress serverAddress = InetAddress.getByName("localhost");

            while (true) {

                System.out.println("\n================================");
                System.out.println("        UDP FILE CLIENT");
                System.out.println("================================");
                System.out.println("1. Script File");
                System.out.println("2. Text File");
                System.out.println("3. Audio File");
                System.out.println("4. Video File");
                System.out.println("5. Exit");

                System.out.print("\nEnter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 5) {
                    System.out.println("Client terminated.");
                    break;
                }

                String fileType;

                switch (choice) {

                    case 1:
                        fileType = "Script";
                        break;

                    case 2:
                        fileType = "Text";
                        break;

                    case 3:
                        fileType = "Audio";
                        break;

                    case 4:
                        fileType = "Video";
                        break;

                    default:
                        System.out.println("Invalid choice!");
                        continue;
                }

                System.out.println("\nSelected: " + fileType + " File");

                System.out.print("Enter file path: ");
                String filePath = sc.nextLine();

                // Remove quotes if user pasted the path with quotes
                filePath = filePath.replace("\"", "");

                File file = new File(filePath);

                if (!file.exists()) {
                    System.out.println("File not found!");
                    continue;
                }

                if (!file.isFile()) {
                    System.out.println("The given path is not a file!");
                    continue;
                }

                String fileName = file.getName();

                // Send file type
                String typeMessage = "TYPE:" + fileType;

                byte[] typeData = typeMessage.getBytes();

                DatagramPacket typePacket = new DatagramPacket(typeData, typeData.length, serverAddress, PORT);

                socket.send(typePacket);

                // Send file name
                byte[] nameData = fileName.getBytes();

                DatagramPacket namePacket = new DatagramPacket(nameData, nameData.length, serverAddress, PORT);

                socket.send(namePacket);

                System.out.println("\nSending " + fileType + " file: " + fileName);

                FileInputStream fis = new FileInputStream(file);

                byte[] buffer = new byte[BUFFER_SIZE];

                int bytesRead;
                int packetNumber = 0;

                while ((bytesRead = fis.read(buffer)) != -1) {

                    DatagramPacket packet = new DatagramPacket(buffer, bytesRead, serverAddress, PORT);

                    socket.send(packet);

                    System.out.println(
                            "Sent packet " + packetNumber +
                            " | Size: " + bytesRead + " bytes"
                    );

                    packetNumber++;
                }

                fis.close();

                // Send END message
                byte[] endData = "END".getBytes();

                DatagramPacket endPacket = new DatagramPacket(endData, endData.length, serverAddress, PORT );

                socket.send(endPacket);

                System.out.println("\nFile sent successfully!");
            }

            socket.close();
            sc.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}





import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDP_client{
    public static void main(String[] args){

        final int PORT = 5000;
        final int BUFFER_SIZE = 60000;

        try{
            Scanner sc = new Scanner(System.in);

            DatagramSocket socket = new DatagramSocket();
            InetAddress serverAddress = InetAddress.getByName("localhost");

            while(true){
                System.out.println("1. Script File");
                System.out.println("2. Text File");
                System.out.println("3. Audio File");
                System.out.println("4. Video File");
                System.out.println("5. Exit");
                String choice = sc.nextInt();
                sc.nextLine();

                if(choice == 5){
                    System.out.print("Client terminated");
                    break;
                }  

                String fileType;

                switch(choice){
                    case 1:
                        fileType = "Script";
                        break;
                    case 2:
                        fileType = "Text";
                        break;
                    case 3:
                        fileType = "Audio";
                        break;
                    case 4:
                        fileType = "Video";
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        continue;                
                }

                System.out.println("selected : " + fileType + " file");

                System.out.print("Enter the file path : ");
                String filePath = sc.nextLine();

                File file = new File(filePath);

                if(!file.exists()){
                    System.out.println("file not found");
                    continue;
                }

                if(!file.isFile()){
                    System.out.println("given path is not a file");
                    continue;
                }

                String fileName = file.getName();

                String typeMessage = "TYPE : " + fileType;
                byte[] typeData = t 
            }
        }
    }
}