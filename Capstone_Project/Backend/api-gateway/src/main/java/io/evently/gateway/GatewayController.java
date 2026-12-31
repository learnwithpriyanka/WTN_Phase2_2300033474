package io.evently.gateway;

import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.*;
import java.time.Duration;
import java.util.*;

@Controller
public class GatewayController {
    private final Environment env;private final WebClient web=WebClient.create();
    public GatewayController(Environment env) { this.env=env; }
    @GetMapping("/api/health") @ResponseBody public Mono<ResponseEntity<Map<String,Object>>> health() {
        return Flux.fromIterable(List.of("auth","event","organizer","ticket","payment","checkin","notification"))
                .flatMap(name->web.get().uri(env.getRequiredProperty("app.services."+name)+"/actuator/health").retrieve().bodyToMono(String.class).timeout(Duration.ofSeconds(3)).map(body->Map.of("name",name,"status","ok")).onErrorReturn(Map.of("name",name,"status","unavailable")))
                .collectList().map(services->{boolean healthy=services.stream().allMatch(s->s.get("status").equals("ok"));return ResponseEntity.status(healthy?200:503).body(Map.of("status",healthy?"ok":"degraded","services",services,"paymentMode","sandbox","gateway","Spring Cloud Gateway"));});
    }
    // Serve the React SPA from the gateway in a packaged/Docker deployment.
    @GetMapping({"/","/discover","/saved","/categories","/settings","/tickets","/tickets/{id}","/events/{id}","/checkout/{id}","/organizer","/organizer/events/new","/organizer/events/{id}/edit","/organizer/check-in","/organizer/reports"})
    public Mono<ResponseEntity<org.springframework.core.io.Resource>> index() {
        var resource=new org.springframework.core.io.ClassPathResource("static/index.html");
        return Mono.just(resource.exists()?ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(resource):ResponseEntity.notFound().build());
    }
}
