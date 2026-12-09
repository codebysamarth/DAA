import java.net.*;

public class UDP_server_multiple {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);
        System.out.println("UDP Server started...");

        byte[] buffer = new byte[1024];

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String message = new String(packet.getData(), 0, packet.getLength());

            System.out.println("Client: " + message);

            String reply = "Message received by server!";
            byte[] data = reply.getBytes();

            DatagramPacket response = new DatagramPacket(data, data.length, packet.getAddress(), packet.getPort());

            socket.send(response);
        }
    }
}




