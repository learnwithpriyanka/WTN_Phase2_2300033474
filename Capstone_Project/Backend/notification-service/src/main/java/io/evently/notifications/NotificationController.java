package io.evently.notifications;

import io.evently.common.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import static io.evently.common.Data.*;

@RestController
public class NotificationController {
    private final Db db;
    public NotificationController(Db db) { this.db=db; }
    @GetMapping("/api/notifications") public Map<String,Object> list() {
        String user=CurrentUser.require().id();
        var rows=db.jdbc.queryForList("SELECT id,title,message,type,link,isRead,createdAt FROM notifications WHERE userId=? ORDER BY createdAt DESC LIMIT 100",user);
        return map("notifications",rows,"unread",db.count("SELECT COUNT(*) FROM notifications WHERE userId=? AND isRead=FALSE",user));
    }
    @PatchMapping("/api/notifications/read") public Map<String,Object> read() { db.jdbc.update("UPDATE notifications SET isRead=TRUE WHERE userId=?",CurrentUser.require().id());return map("ok",true); }
}
