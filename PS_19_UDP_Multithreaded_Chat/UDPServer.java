import java.net.*;
import java.util.ArrayList;

public class UDPServer {
    // A list to remember the network address (IP + Port) of every client
    static ArrayList<SocketAddress> allClients = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        DatagramSocket serverSocket = new DatagramSocket(5000);
        System.out.println("UDP Group Server Started! Waiting for messages...");
        
        byte[] buffer = new byte[1024];

        // MAIN THREAD: Continuously receive packets and broadcast them
        while (true) {
            // 1. Receive incoming packet from ANY client
            DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
            serverSocket.receive(receivePacket);

            String msg = new String(receivePacket.getData(), 0, receivePacket.getLength());
            SocketAddress senderAddress = receivePacket.getSocketAddress();

            // 2. If this is a brand new person, add them to our broadcast list
            if (!allClients.contains(senderAddress)) {
                allClients.add(senderAddress);
                System.out.println("--- New Client Joined: " + senderAddress + " ---");
            }

            System.out.println("Received: " + msg);

            // 3. BROADCAST: Send this message to EVERY client EXCEPT the sender
            byte[] sendData = msg.getBytes();
            for (SocketAddress clientAddr : allClients) {
                if (!clientAddr.equals(senderAddress)) {
                    DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientAddr);
                    serverSocket.send(sendPacket);
                }
            }
        }
    }
}