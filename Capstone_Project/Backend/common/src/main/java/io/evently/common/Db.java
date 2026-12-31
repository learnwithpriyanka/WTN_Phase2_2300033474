package io.evently.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class Db {
    public final JdbcTemplate jdbc;
    public Db(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Map<String,Object> optional(String sql,Object... args) { var rows=jdbc.queryForList(sql,args); return rows.isEmpty() ? null : new LinkedHashMap<>(rows.getFirst()); }
    public Map<String,Object> one(String sql,Object... args) { var row=optional(sql,args); if(row==null) throw new ApiException(404,"This record could not be found."); return row; }
    public int count(String sql,Object... args) { Number value=jdbc.queryForObject(sql,Number.class,args); return value==null ? 0 : value.intValue(); }
}
