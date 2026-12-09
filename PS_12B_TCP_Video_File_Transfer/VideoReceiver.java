
import java.io.*;
import java.net.*;

class VideoReceiver {
    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(7200);
        System.out.println("Waiting for sender...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());

        String name = new File(in.readUTF()).getName();
        long size = in.readLong();

        String n = name.toLowerCase();

        if (!(n.endsWith(".mp4") || n.endsWith(".mkv") ||
              n.endsWith(".avi") || n.endsWith(".mov") ||
              n.endsWith(".wmv") || n.endsWith(".webm"))) {
            System.out.println("Invalid video file!");
            s.close();
            ss.close();
            return;
        }

        FileOutputStream out = new FileOutputStream("received_" + name);

        byte[] buffer = new byte[8192];
        long received = 0;
        int count;

        while (received < size) {
            count = in.read(buffer, 0,
                    (int)Math.min(buffer.length, size - received));

            if (count == -1) break;

            out.write(buffer, 0, count);
            received += count;
        }

        out.close();
        s.close();
        ss.close();

        if (received == size)
            System.out.println("Video received: " + name);
        else
            System.out.println("Transfer incomplete!");
    }
}
