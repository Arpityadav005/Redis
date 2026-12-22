
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CommandHandler {

    private final RedisStore redisStore;

    public CommandHandler(RedisStore redisStore) {
        this.redisStore = redisStore;
    }

    public String handleCommand(List<String> commandArguments) {

        String command = commandArguments.get(0).toUpperCase();

        String respResponse = "";

        switch (command) {

            case "PING":
                respResponse = "+PONG\r\n";
                break;

            case "ECHO": {

                String message = String.join(
                    " ",
                    commandArguments.subList(1, commandArguments.size())
                );

                int messageLength = message.getBytes(
                    StandardCharsets.UTF_8
                ).length;

                respResponse = "$" + messageLength +
                    "\r\n" + message + "\r\n";

                break;
            }

            case "SET": {

                String key = commandArguments.get(1);
                String value = commandArguments.get(2);

                Long expiryDurationMillis = null;

                if (commandArguments.size() == 5 &&
                    commandArguments.get(3).equalsIgnoreCase("PX")) {

                    expiryDurationMillis =
                        Long.parseLong(commandArguments.get(4));
                }

                redisStore.set(key, value, expiryDurationMillis);

                respResponse = "+OK\r\n";
                break;
            }

            case "GET": {

                String getKey = commandArguments.get(1);

                Object storedValue = redisStore.get(getKey);

                if (storedValue == null) {
                    respResponse = "$-1\r\n";
                    break;
                }

                String stringValue = (String) storedValue;

                int valueLength = stringValue.getBytes(
                    StandardCharsets.UTF_8
                ).length;

                respResponse = "$" + valueLength +
                    "\r\n" + stringValue + "\r\n";

                break;
            }

            case "RPUSH": {

                String listKey = commandArguments.get(1);

                int resSize = redisStore.rightPush(
                    listKey,
                    commandArguments.subList(2, commandArguments.size())
                );

                respResponse = ":" + resSize + "\r\n";
                break;
            }

            case "LRANGE": {

                String listKey = commandArguments.get(1);

                List<String> rangeResult = redisStore.listRange(
                    listKey,
                    commandArguments.subList(2, 4)
                );

                StringBuilder response = new StringBuilder();

                // RESP array header
                response.append("*")
                        .append(rangeResult.size())
                        .append("\r\n");

                // Convert each element into a RESP bulk string
                for (String element : rangeResult) {

                    int byteLength = element.getBytes(
                        StandardCharsets.UTF_8
                    ).length;

                    response.append("$")
                            .append(byteLength)
                            .append("\r\n")
                            .append(element)
                            .append("\r\n");
                }

                respResponse = response.toString();
                
                break;
            }

            case "LPUSH":{
                String key = commandArguments.get(1);
                int resSize = redisStore.leftPush(key, commandArguments.subList(2, commandArguments.size()));
                respResponse = ":" + resSize + "\r\n";
                break;

            }

            case "LLEN":{
                String key = commandArguments.get(1);
                int resSize = redisStore.listLength(key);
                respResponse = ":" + resSize + "\r\n";
                break;

            }

            case "LPOP":{
                String key = commandArguments.get(1);
                
                int targetElements = 1;
                if(commandArguments.size()==3){
                    targetElements = Integer.parseInt(commandArguments.get(2));    
                }
                List<String> resList = redisStore.leftPop(key,targetElements);
                if(resList == null){
                    respResponse = "$-1\r\n";
                }
                else if(resList.size()==1){
                    int byteLength = resList.get(0).getBytes(StandardCharsets.UTF_8).length;
                    respResponse = "$"+byteLength+"\r\n"+resList.get(0)+"\r\n";
                }
                else{
                   StringBuilder response = new StringBuilder();
                   response.append("*").append(resList.size()).append("\r\n");
                   for(String element : resList){
                    int byteLenth = element.getBytes(StandardCharsets.UTF_8).length;
                    response.append("$").append(byteLenth).append("\r\n").append(element).append("\r\n");

                   }

                   respResponse = response.toString();
                }
                break;
            }


            default:
                respResponse = "-ERR unknown command\r\n";
                
        }

        return respResponse;
    }
}
