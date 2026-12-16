
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {

    public static void main(String[] args) {

        System.out.println("Logs from your program will appear here!");

        ServerSocket serverSocket = null;
        int port = 6379;

        HashMap<String,String> hashMap = new HashMap<>();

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
                            ArrayList<String> clientReq = new ArrayList<>();
                            String message = new String(buffer,0,bytesRead);
                            String[] parts = message.split("\r\n");
                            int arraySize = Integer.parseInt(parts[0].substring(1));
                            for(int i=0;i<arraySize;i++){
                                clientReq.add(parts[2+(i*2)]);
                            }  

                            String value = String.join(" ", clientReq.subList(1, clientReq.size()));
                            String command = clientReq.get(0).toUpperCase();

                            String response = "";

                            switch (command) {

                                case "PING":
                                    response = "+PONG\r\n";
                                    break;

                                case "ECHO":
                                    int length = value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;

                                    response = "$" + length + "\r\n"+ value + "\r\n";
                                    break;
                                case "SET":
                                    hashMap.put(clientReq.get(1), clientReq.get(2));
                                    response = "+OK\r\n";
                                    break;

                                case "GET":
                                    String keyValue = hashMap.get(clientReq.get(1));
                                    if (keyValue == null) {
                                        response = "$-1\r\n";
                                        break;
                                    }
                                    int lengthV = keyValue.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
                                    response = "$"+lengthV+"\r\n"+keyValue+"\r\n";
                                    break;           

                                default:
                                    response = "-ERR unknown command\r\n";
                            }

                            clientSocket.getOutputStream()
                                .write(response.getBytes(java.nio.charset.StandardCharsets.UTF_8));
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
