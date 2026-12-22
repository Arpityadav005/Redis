
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    
    public synchronized int rightPush(String key, List<String> elements) {
        
        Object value = data.get(key);
        List<String> arrValue;
        if(value == null ){
            arrValue = new ArrayList<>();;
            arrValue.addAll(elements);
            data.put(key, arrValue);
        }else{
            arrValue = (List<String>) value;
            arrValue.addAll(elements);
        }

        return arrValue.size();
    
    }

    public synchronized List<String> listRange(String key, List<String> elements){

        List<String> empList = new ArrayList<>();
        int start = Integer.parseInt(elements.get(0));
    
        int end = Integer.parseInt(elements.get(1));
        Object value = data.get(key);

        if(value == null){
            return empList;
        }
        List<String> eleList = (List<String>) value;

        if(start<0){
            start += eleList.size();
            if(start<0) start = 0;
        }
        if(end<0){ 
            end += eleList.size();
            if(end<0) return  empList;
        } 

        if(start >= eleList.size()){
            return empList;
        }
        if(start > end){
            return empList;
        }
        if(end >= eleList.size()){
            end = eleList.size()-1;
        }
        
        return  new ArrayList<>(eleList.subList(start, end+1));
        

    }

    public synchronized int leftPush(String key,List<String> elements){

        Object value = data.get(key);
        List<String> eleList;
        if(value == null){
            eleList = new ArrayList<>();
          for (int i = 0; i < elements.size(); i++) {
                eleList.add(0, elements.get(i));
            }
            data.put(key, eleList);
        }
        else{
            eleList = (List<String>) value;
            for(int i =0 ;i<elements.size();i++){
                eleList.add(0, elements.get(i));
            }
        }

        return eleList.size();


    }

    public synchronized int listLength(String key){
        Object value = data.get(key);
        if(value == null){
            return 0;
        }else{
            return ((List<String>)value).size();
        }

    }

    public synchronized List<String> leftPop(String key,int targetElements){
        Object value = data.get(key);
        List<String> resList = new ArrayList<>();
        if(value == null){
            return  null;
        }
        List<String> list = (List<String>) value;

        if (list.isEmpty()) {
            return  null;
        }
        for(int i=0;i<targetElements;i++){
            resList.add(list.remove(0));
        }

        return resList;
    }

    
}

