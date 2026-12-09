import java.io.*;
import java.net.*;

public class UDP_server {

    public static void main(String[] args) {

        final int PORT = 5000;
        final int BUFFER_SIZE = 60000;

        try {

            DatagramSocket socket = new DatagramSocket(PORT);

            System.out.println("================================");
            System.out.println("        UDP FILE SERVER");
            System.out.println("================================");
            System.out.println("Server started...");
            System.out.println("Waiting for file...\n");

            while (true) {

                byte[] buffer = new byte[BUFFER_SIZE];

                // Receive file type
                DatagramPacket typePacket = new DatagramPacket( buffer, buffer.length);

                socket.receive(typePacket);

                String typeMessage = new String(typePacket.getData(), 0, typePacket.getLength());

                if (!typeMessage.startsWith("TYPE:")) {
                    System.out.println("Invalid file type!");
                    continue;
                }

                String fileType = typeMessage.substring(5);

                System.out.println("File Type: " + fileType);

                // Receive file name
                byte[] nameBuffer = new byte[1024]; 

                DatagramPacket namePacket = new DatagramPacket(nameBuffer, nameBuffer.length);

                socket.receive(namePacket);

                String fileName = new String( namePacket.getData(), 0, namePacket.getLength());

                System.out.println("File Name: " + fileName);

                String outputFile = "received_" + fileName;

                FileOutputStream fos = new FileOutputStream(outputFile);

                int packetNumber = 0;

                while (true) {

                    byte[] dataBuffer = new byte[BUFFER_SIZE];

                    DatagramPacket packet = new DatagramPacket(dataBuffer, dataBuffer.length);

                    socket.receive(packet);

                    String message = new String(packet.getData(), 0, packet.getLength());

                    // Check END message
                    if (message.equals("END")) {
                        break;
                    }

                    fos.write(packet.getData(), 0, packet.getLength());

                    System.out.println("Received packet " + packetNumber + " | Size: " + packet.getLength() + " bytes");

                    packetNumber++;
                }

                fos.close();

                System.out.println( "\n" + fileType + " file received successfully!");
                System.out.println("Saved as: " + outputFile);
                System.out.println("\nWaiting for next file...");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
