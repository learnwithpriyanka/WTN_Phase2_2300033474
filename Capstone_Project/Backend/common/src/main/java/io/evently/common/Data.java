package io.evently.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.format.DateTimeFormatterBuilder;
import java.util.*;

@Component
public class Data {
    private final ObjectMapper mapper;
    public Data(ObjectMapper mapper) { this.mapper = mapper; }
    public String json(Object value) { try { return mapper.writeValueAsString(value); } catch (Exception e) { throw new IllegalArgumentException("Cannot encode data",e); } }
    public Map<String,Object> object(String json) { try { return mapper.readValue(json,new TypeReference<>() {}); } catch (Exception e) { throw new IllegalArgumentException("Invalid JSON",e); } }
    public static Map<String,Object> map(Object... pairs) { Map<String,Object> result = new LinkedHashMap<>(); for(int i=0;i<pairs.length;i+=2) result.put(pairs[i].toString(),pairs[i+1]); return result; }
    public static String now() { return iso(Instant.now()); }
    public static String iso(Instant value) { return new DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(value); }
    public static String text(Map<String,?> value,String key) { return Objects.toString(value.get(key),""); }
    public static int number(Map<String,?> value,String key) { Object v=value.get(key); return v instanceof Number n ? n.intValue() : Integer.parseInt(v.toString()); }
    public static long amount(Map<String,?> value,String key) { Object v=value.get(key); return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString()); }
    @SuppressWarnings("unchecked") public static Map<String,Object> nested(Map<String,?> value,String key) { return (Map<String,Object>)value.get(key); }
    @SuppressWarnings("unchecked") public static List<Map<String,Object>> list(Map<String,?> value,String key) { return (List<Map<String,Object>>)value.getOrDefault(key,null); }
    public static String id() { return UUID.randomUUID().toString(); }
}
