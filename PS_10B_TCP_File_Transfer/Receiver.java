
import java.io.*;
import java.net.*;
import java.util.*;

public class Receiver {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Waiting for sender...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());

        String name = new File(in.readUTF()).getName();
        long size = in.readLong();

        String ext = name.substring(name.lastIndexOf(".") + 1);

        String[] types = {"txt", "java", "c", "cpp", "py",
                          "html", "css", "js", "xml", "json"};

        if (!Arrays.asList(types).contains(ext.toLowerCase())) {
            System.out.println("Invalid text file!");
            s.close();
            ss.close();
            return;
        }

        FileOutputStream fos = new FileOutputStream("received_" + name);

        byte[] buffer = new byte[4096];
        int n;
        long received = 0;

        while (received < size) {
            n = in.read(buffer, 0,
                (int)Math.min(buffer.length, size - received));

            if (n == -1) break;

            fos.write(buffer, 0, n);
            received += n;
        }

        fos.close();

        System.out.println("File received successfully!");
        System.out.println("Saved as: received_" + name);

        s.close();
        ss.close();
    }
}
