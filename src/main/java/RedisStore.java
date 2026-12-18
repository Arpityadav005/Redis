
import java.util.HashMap;
import java.util.Map;

public class RedisStore {

    private final Map<String, Object> data = new HashMap<>();
    private final Map<String, Long> expiryTimes = new HashMap<>();

    // Store a value with optional expiry
    public synchronized void set(
        String key,
        Object value,
        Long expiryDurationMillis
    ) {

        data.put(key, value);

        if (expiryDurationMillis != null) {

            long expiryTimestampMillis =
                System.currentTimeMillis() + expiryDurationMillis;

            expiryTimes.put(key, expiryTimestampMillis);

        } else {
            // Normal SET removes any previous expiry
            expiryTimes.remove(key);
        }
    }

    // Retrieve a value and check expiry
    public synchronized Object get(String key) {

        Long expiryTimestampMillis = expiryTimes.get(key);

        if (expiryTimestampMillis != null &&
            System.currentTimeMillis() >= expiryTimestampMillis) {

            data.remove(key);
            expiryTimes.remove(key);

            return null;
        }

        return data.get(key);
    }
}
