
import java.io.*;
import java.net.*;
import java.util.*;

public class Sender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter file path: ");
        File file = new File(sc.nextLine());

        String name = file.getName();
        String ext = name.substring(name.lastIndexOf(".") + 1);

        String[] types = {"txt", "java", "c", "cpp", "py",
                          "html", "css", "js", "xml", "json"};

        if (!file.exists() || !file.isFile() ||
            !Arrays.asList(types).contains(ext.toLowerCase())) {
            System.out.println("Invalid text file!");
            return;
        }

        Socket s = new Socket("localhost", 5000);

        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        FileInputStream fis = new FileInputStream(file);

        out.writeUTF(name);
        out.writeLong(file.length());

        byte[] buffer = new byte[4096];
        int n;

        while ((n = fis.read(buffer)) != -1)
            out.write(buffer, 0, n);

        out.flush();

        System.out.println("File sent successfully!");

        fis.close();
        s.close();
    }
}
