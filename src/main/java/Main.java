
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("Logs from your program will appear here!");

        int port = 6379;

        RedisStore redisStore = new RedisStore();
        CommandHandler commandHandler = new CommandHandler(redisStore);

        ServerSocket serverSocket = null;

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

                            String message = new String(
                                buffer, 0, bytesRead,      // starting from 0th index to the end which is lenght of buffer
                                java.nio.charset.StandardCharsets.UTF_8
                            );

                            String[] parts = message.split("\r\n");

                            int arraySize = Integer.parseInt(
                                parts[0].substring(1)
                            );

                            List<String> commandArguments = new ArrayList<>();

                            for (int i = 0; i < arraySize; i++) {
                                commandArguments.add(parts[2 + (i * 2)]);
                            }

                            // Delegate command processing
                            String respResponse =
                                commandHandler.handleCommand(commandArguments);

                            clientSocket.getOutputStream().write(
                                respResponse.getBytes(
                                    java.nio.charset.StandardCharsets.UTF_8
                                )
                            );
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
