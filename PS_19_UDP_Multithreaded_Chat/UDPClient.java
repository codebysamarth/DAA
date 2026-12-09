import java.net.*;
import java.util.Scanner;

public class UDPClient {
    public static void main(String[] args) throws Exception {
        // We use port 0 so the OS assigns a random free port to this specific client
        DatagramSocket socket = new DatagramSocket(0);
        InetAddress serverIP = InetAddress.getByName("localhost");
        int serverPort = 5000;

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your Name (e.g., Client1): ");
        String myName = scanner.nextLine();
        
        System.out.println("Welcome to the UDP Group Chat, " + myName + "! Start typing...");

        // THREAD 1 (Background): Listen for broadcast messages from the server
        Thread receiveThread = new Thread(new Runnable() {
            public void run() {
                try {
                    byte[] buffer = new byte[1024];
                    while (true) {
                        DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
                        socket.receive(receivePacket);
                        
                        String incomingMsg = new String(receivePacket.getData(), 0, receivePacket.getLength());
                        System.out.println(incomingMsg);
                    }
                } catch (Exception e) {}
            }
        });
        receiveThread.start();

        // THREAD 2 (Main): Read keyboard and send messages instantly (No waiting/ACKs!)
        while (true) {
            String typedMsg = scanner.nextLine();
            
            // Attach the name to the message so others know who sent it
            String finalMsg = myName + ": " + typedMsg; 
            
            byte[] sendData = finalMsg.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverIP, serverPort);
            socket.send(sendPacket);
        }
    }
}