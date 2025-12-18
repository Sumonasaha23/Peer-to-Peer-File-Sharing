import java.io.*;
import java.net.*;

public class Server {

    public static void main(String[] args) {
        try {
	  while(true){
            ServerSocket serverSocket = new ServerSocket(PORT_NO);
            System.out.println("Server started on port <PORT_NO>");

            Socket clientA = serverSocket.accept();
	    DataInputStream disA=new DataInputStream(clientA.getInputStream()); String nameA=disA.readUTF(); 
            System.out.println(nameA+" connected");

            Socket clientB = serverSocket.accept();
            DataInputStream disB=new DataInputStream(clientB.getInputStream()); String nameB=disB.readUTF();
            System.out.println(nameB+" connected");
      
            DataOutputStream dosA=new DataOutputStream(clientA.getOutputStream());    dosA.writeUTF(nameB);
            DataOutputStream dosB=new DataOutputStream(clientB.getOutputStream());    dosB.writeUTF(nameA);

            new Forward(clientA, clientB,nameA,nameB).start();
            new Forward(clientB, clientA,nameB,nameA).start();
           }

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

class Forward extends Thread {
    Socket sender, receiver;     String sname,rname;

    Forward(Socket s, Socket r,String Sendername,String Receivername) {
        sender = s; receiver = r;
        sname=Sendername; rname=Receivername;
    }

    public void run() {
        try {
            DataInputStream dis = new DataInputStream(sender.getInputStream());
            DataOutputStream dos = new DataOutputStream(receiver.getOutputStream());
           while(true){
            String fileName = dis.readUTF();
            long size = dis.readLong();

            dos.writeUTF(fileName);
            dos.writeLong(size);
           
            byte[] buffer = new byte[4096];
            int read;

            while (size > 0 && (read = dis.read(buffer)) != -1) {
                dos.write(buffer, 0, read);
                size -= read;
            }

            dos.flush();
            System.out.println("File forwarded: " + fileName +"  To: "+rname+"  From: "+sname);
           }

        } catch (Exception e) {
            System.out.println("Forward error: " + e.getMessage());
        }
    }
}
