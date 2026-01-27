package org.example;
import java.net.*;
import java.io.*;


public class Main {




    public static void main(String[] args) throws IOException {

        ServerSocket socket = new ServerSocket(9090);
        Socket clientSocket = socket.accept();

        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(),true);

        long t = 1;
        while (t>0) {
            String m = in.readLine();
            if (m!=null && !m.isEmpty()) {
                System.out.println(m);
                out.write(m);
            }

            t++;
        }

        clientSocket.close();
        socket.close();
    }
}