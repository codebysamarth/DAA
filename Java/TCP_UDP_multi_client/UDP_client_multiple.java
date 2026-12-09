import java.net.*;
import java.util.Scanner;

public class UDP_client_multiple {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("localhost");

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter message (exit to quit): ");
            String message = sc.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            byte[] data = message.getBytes();

            DatagramPacket packet = new DatagramPacket(data, data.length, address, 5000);

            socket.send(packet);

            byte[] buffer = new byte[1024];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);

            socket.receive(response);

            System.out.println("Server: " + new String(response.getData(), 0, response.getLength()));
        }

        socket.close();
        sc.close();
    }
}










import java.net.*;
import java.util.Scanner;

public class UDP_Client_multiple{
    public static void main(String[] args) throws Exception {
         
        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("localhost");

        Scanner sc = new Scanner(System.in);

        while(true){
            System.out.print("Enter the message : ");
            String message = sc.nextLine();

            if(message.equalsIgnoreCase()){
                break;
            }

            byte[] data = message.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, 5000);
            socket.send(packet);

            byte[] buffer = new byte[1024];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);
            socket.receive(response);

            System.out.println("Server : " + new String(response.getData(), 0, 0, getLenght()));
        }
        socket.close();
        sc.close();
    }
}