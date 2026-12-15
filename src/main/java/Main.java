
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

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
                        while ((bytesRead = inputStream.read(buffer)) != -1) {

                            String message = new String(buffer, 0, bytesRead);

                            String[] parts = message.split("\r\n");

                            for (int i = 0; i < parts.length; i++) {
                                System.out.println("Index " + i + " = " + parts[i]);
                            }
                            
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
