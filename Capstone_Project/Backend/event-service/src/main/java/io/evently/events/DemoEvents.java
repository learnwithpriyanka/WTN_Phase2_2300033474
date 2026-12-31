package io.evently.events;

import io.evently.common.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.time.*;
import java.util.*;
import static io.evently.common.Data.*;

@Component
public class DemoEvents implements ApplicationRunner {
    private final Db db;private final EventService events;private final boolean demo;
    public DemoEvents(Db db,EventService events,@Value("${app.seed-demo}") boolean demo) { this.db=db;this.events=events;this.demo=demo; }
    @Override public void run(ApplicationArguments args) {
        for(var row:List.of(List.of("technology","Technology","#7656ed"),List.of("design","Design","#ee8e58"),List.of("business","Business","#4288ce"),List.of("music","Music","#da68a3"),List.of("wellness","Wellness","#4a9c83"),List.of("food","Food & drink","#dc9242"),List.of("community","Community","#7b87b5"))) db.jdbc.update("INSERT IGNORE INTO categories VALUES (?,?,?)",row.get(0),row.get(1),row.get(2));
        if(!demo || db.count("SELECT COUNT(*) FROM events WHERE organizerId='user_organizer'")>0) return;
        var seeds=List.of(
            List.of("Tech Forward Summit","Big ideas. Bold builders. A full day at the intersection of technology and possibility.","technology","Bengaluru","Bangalore International Centre","conference","149900","350"),
            List.of("Designers, After Hours","A little inspiration, a few new friends, and a fresh perspective on everything design.","design","Mumbai","The Design Foundry","design","79900","120"),
            List.of("The Founders’ Table","Real conversations with people building what comes next. Leave the pitch deck at home.","business","Bengaluru","WeWork Galaxy","startup","0","80"),
            List.of("Sunset Sessions","An open-air evening of independent artists, warm lights, and your new favorite songs.","music","Pune","The Urban Amphitheatre","music","129900","250"),
            List.of("Build Something with AI","From a blank canvas to your first AI-powered app. A hands-on workshop for curious minds.","technology","Hyderabad","T-Hub Innovation Campus","workshop","99900","60"),
            List.of("A Sunday for Yourself","Slow down. Stretch out. Find a little space for yourself with a morning of mindful movement.","wellness","Bengaluru","Cubbon Park","wellness","49900","50"),
            List.of("The Weekend Food Club","Small plates, local makers, and flavors worth sharing. Come hungry and bring a friend.","food","Mumbai","The Courtyard","food","69900","100"),
            List.of("Good People, Great Ideas","Meet your local creative community over coffee, side projects, and good conversation.","community","Delhi","Social Commons","community","0","75"));
        int index=0;
        for(var row:seeds) {
            Instant start=LocalDate.now(ZoneOffset.UTC).plusDays(18+index++*3L).atTime(4,30).toInstant(ZoneOffset.UTC);
            String description=row.get(1)+"\n\nSome of the best things happen when the right people find themselves in the same room. Join students, professionals, and curious people for an experience designed to inspire and connect.\n\nWhat to expect\n• Thought-provoking sessions from people who love what they do\n• Time to connect, ask questions, and exchange ideas\n• A welcoming atmosphere — everyone belongs here\n• Refreshments and good conversation\n\nDoors open 30 minutes early. Bring your QR ticket and a photo ID. All experience levels are welcome.\n\nThis is a sample event in the Evently demo. No actual admission is sold and payments are simulated.";
            events.create(new EventInput(row.get(0),row.get(1),description,row.get(2),row.get(3),row.get(4),"12 Community Road, "+row.get(3),iso(start),iso(start.plus(Duration.ofHours(4))),"Asia/Kolkata",Long.parseLong(row.get(6)),Integer.parseInt(row.get(7)),row.get(5),"published"),new CurrentUser("user_organizer","Evently Collective","maya@evently.local","organizer"));
        }
    }
}
