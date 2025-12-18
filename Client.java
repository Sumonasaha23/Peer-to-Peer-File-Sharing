import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    static final String SHARE = "share/";
    static final String DOWNLOAD = "download/";

    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            Socket socket = new Socket("SERVER_IP", 5000);

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            System.out.println("Enter your name: "); String clientName=sc.next(); dos.writeUTF(clientName);
            String peerName=dis.readUTF();   System.out.println("Connected with: "+peerName);
          while(true){
            System.out.println("1.Send File\n2.Receive File\n3.Exit");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
           switch(choice){
            case 1:
                System.out.print("Enter filename: ");
                String fileName = sc.next();

                File file = new File(SHARE + fileName);
                if (!file.exists()) {
                    System.out.println("File not found");
                    return;
                }

                dos.writeUTF(fileName);
                dos.writeLong(file.length());

                FileInputStream fis = new FileInputStream(file);
                byte[] buffer = new byte[4096];
                int read;

                while ((read = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, read);
                }

                fis.close();
                dos.flush();
                System.out.println(fileName+" sent to "+peerName); break;

            case 2:
                String fName = dis.readUTF();
                long size = dis.readLong();

                FileOutputStream fos = new FileOutputStream(DOWNLOAD + fName);
                byte[] buffer2 = new byte[4096];
                int read2;

                while (size > 0 && ( read2 = dis.read(buffer2)) != -1) {
                    fos.write(buffer2, 0, read2);
                    size -= read2;
                }

                fos.close();
                System.out.println(fName+" received from " + peerName); break;
            case 3:
                socket.close();
                System.out.println("Client exited");   System.exit(0);
            default:
                System.out.println("Invalid Choice. Try Again"); break;
         }
         }
        } catch (Exception e) {
            System.out.println("Client error: Server is offline");
        }
    }
}
