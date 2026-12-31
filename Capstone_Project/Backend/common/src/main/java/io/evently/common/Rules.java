package io.evently.common;

import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

public final class Rules {
    private Rules() {}
    public static long fee(long subtotal) { return (subtotal*5+50)/100; }
    public static void dates(String start,String end,String timezone) {
        Instant s=Instant.parse(start),e=Instant.parse(end); ZoneId.of(timezone);
        if(!s.isAfter(Instant.now())) throw new ApiException(400,"The event must start in the future.");
        if(!e.isAfter(s)) throw new ApiException(400,"The end time must be after the start time.");
    }
    public static String csv(List<Map<String,Object>> rows,List<String> columns) {
        var lines=new ArrayList<String>(); lines.add(String.join(",",columns.stream().map(Rules::quote).toList()));
        for(var row:rows) lines.add(String.join(",",columns.stream().map(c->quote(Objects.toString(row.get(c),""))).toList()));
        return "\uFEFF"+String.join("\r\n",lines);
    }
    private static String quote(String value) {
        if(!value.isEmpty() && "=+-@\t\r".indexOf(value.charAt(0))>=0) value="'"+value;
        return "\""+value.replace("\"","\"\"")+"\"";
    }
}
