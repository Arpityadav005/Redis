
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        System.out.println("Logs from your program will appear here!");

        ServerSocket serverSocket = null;
        int port = 6379;

        try {
            serverSocket = new ServerSocket(port);

            // Allow address reuse
            serverSocket.setReuseAddress(true);

            while (true) {

                // Accept client connection
                Socket clientSocket = serverSocket.accept();
                
                // Create a separate thread for each client
                Thread clientThread = new Thread(() -> {

                    try {
                        InputStream inputStream = clientSocket.getInputStream();

                        byte[] buffer = new byte[1024];
                        int bytesRead;
                        ArrayList<String> clientReq = new ArrayList<>();
                        while ((bytesRead = inputStream.read(buffer)) != -1) {    
                            String message = new String(buffer,0,bytesRead);
                            String[] parts = message.split("\r\n");
                            int arraySize = Integer.parseInt(parts[0].substring(1));
                            for(int i=0;i<arraySize;i++){
                                clientReq.add(parts[2+(i*2)]);
                            }  
                            System.out.println(clientReq);                   
                            clientSocket.getOutputStream()
                                    .write("+PONG\r\n".getBytes());
                        }

                        clientSocket.close();

                    } catch (IOException e) {
                        System.out.println("IOException: " + e.getMessage());
                    }

                });

                clientThread.start();
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());

        } finally {
            try {
                if (serverSocket != null) {
                    serverSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
        }
    }
}
