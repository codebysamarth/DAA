
import java.io.*;
import java.net.*;
import java.util.*;

class VideoSender {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter video file path: ");
        File file = new File(sc.nextLine().trim());

        String name = file.getName().toLowerCase();

        if (!file.exists() || !file.isFile() ||
            !(name.endsWith(".mp4") || name.endsWith(".mkv") ||
              name.endsWith(".avi") || name.endsWith(".mov") ||
              name.endsWith(".wmv") || name.endsWith(".webm"))) {

            System.out.println("Invalid video file!");
            return;
        }

        Socket s = new Socket("localhost", 7200);

        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        FileInputStream in = new FileInputStream(file);

        out.writeUTF(file.getName());
        out.writeLong(file.length());

        byte[] buffer = new byte[8192];
        int count;

        while ((count = in.read(buffer)) != -1)
            out.write(buffer, 0, count);

        out.flush();

        System.out.println("Video sent successfully!");

        in.close();
        s.close();
    }
}
