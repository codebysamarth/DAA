
import java.net.*;
import java.util.*;

public class UDPServer {
    static DatagramSocket socket;
    static Set<String> clients = new HashSet<>();

    public static void main(String[] args) throws Exception {
        socket = new DatagramSocket(5000);
        System.out.println("UDP Server Started");

        while (true) {
            byte[] data = new byte[1024];
            DatagramPacket p = new DatagramPacket(data, data.length);
            socket.receive(p);

            String msg = new String(p.getData(), 0, p.getLength());
            String key = p.getAddress().getHostAddress() + ":" + p.getPort();

            new Thread(() -> {
                try {
                    synchronized (clients) {
                        clients.add(key);

                        for (String c : clients) {
                            if (!c.equals(key)) {
                                String[] a = c.split(":");
                                DatagramPacket reply = new DatagramPacket(
                                    msg.getBytes(), msg.getBytes().length,
                                    InetAddress.getByName(a[0]),
                                    Integer.parseInt(a[1]));
                                socket.send(reply);
                            }
                        }
                    }
                    System.out.println(msg);
                } catch (Exception e) {
                    System.out.println(e);
                }
            }).start();
        }
    }
}
