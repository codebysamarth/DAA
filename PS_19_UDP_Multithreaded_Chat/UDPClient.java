
import java.net.*;
import java.util.*;

public class UDPClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress ip = InetAddress.getByName("127.0.0.1");

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        // Receiving thread
        new Thread(() -> {
            try {
                while (true) {
                    byte[] data = new byte[1024];
                    DatagramPacket p = new DatagramPacket(data, data.length);
                    socket.receive(p);
                    System.out.println("\n" +
                        new String(p.getData(), 0, p.getLength()));
                }
            } catch (Exception e) {
                System.out.println("Receiver stopped");
            }
        }).start();

        System.out.println("Chat Started. Type exit to quit.");

        while (true) {
            String msg = sc.nextLine();

            if (msg.equalsIgnoreCase("exit"))
                break;

            byte[] data = (name + ": " + msg).getBytes();

            socket.send(new DatagramPacket(
                data, data.length, ip, 5000));
        }

        socket.close();
    }
}
