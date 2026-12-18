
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
        HashMap<String,Long> keyTime = new HashMap<>();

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
                                    String key = clientReq.get(1);
                                    String setValue = clientReq.get(2);

                                    hashMap.put(key, setValue);

                                    if (clientReq.size() == 5 &&
                                        clientReq.get(3).equalsIgnoreCase("PX")) {

                                        long expiryDuration = Long.parseLong(clientReq.get(4));
                                        long expiryTime = System.currentTimeMillis() + expiryDuration;

                                        keyTime.put(key, expiryTime);

                                    } else {
                                        keyTime.remove(key);
                                    }

                                    response = "+OK\r\n";
                                    break;

                                case "GET":
                                    String getKey = clientReq.get(1);

                                    Long expiryTime = keyTime.get(getKey);

                                    if (expiryTime != null &&
                                        System.currentTimeMillis() >= expiryTime) {

                                        hashMap.remove(getKey);
                                        keyTime.remove(getKey);

                                        response = "$-1\r\n";
                                        break;
                                    }

                                    String keyValue = hashMap.get(getKey);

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
