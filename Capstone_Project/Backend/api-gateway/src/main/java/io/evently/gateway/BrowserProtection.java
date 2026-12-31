package io.evently.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.server.*;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BrowserProtection implements WebFilter,Ordered {
    private final Set<String> origins;private final Map<String,Bucket> limits=new ConcurrentHashMap<>();
    public BrowserProtection(@Value("${app.allowed-origins}") String origins) { this.origins=new HashSet<>(Arrays.asList(origins.split(","))); }
    private record Bucket(long window,int requests) {}
    @Override public int getOrder() { return -200; }
    @Override public Mono<Void> filter(ServerWebExchange exchange,WebFilterChain chain) {
        var request=exchange.getRequest();String path=request.getPath().value();
        if(!path.startsWith("/api/")) return chain.filter(exchange);
        String origin=request.getHeaders().getOrigin();HttpMethod method=request.getMethod();
        if(!Set.of(HttpMethod.GET,HttpMethod.HEAD,HttpMethod.OPTIONS).contains(method) && origin!=null) {
            String same=request.getURI().getScheme()+"://"+request.getHeaders().getFirst("Host");
            if(!origins.contains(origin) && !origin.equals(same)) return GatewaySecurity.json(exchange,403,"Cross-origin request blocked.");
        }
        if(request.getHeaders().getContentLength()>100000) return GatewaySecurity.json(exchange,413,"Request body is too large.");
        String ip=request.getRemoteAddress()==null?"unknown":request.getRemoteAddress().getAddress().getHostAddress();
        boolean login=path.equals("/api/auth/login") || path.equals("/api/auth/register");long window=Instant.now().getEpochSecond()/(login?900:60);
        String key=ip+(login?":auth":":api");
        Bucket bucket=limits.compute(key,(k,b)->b==null || b.window()!=window?new Bucket(window,1):new Bucket(window,b.requests()+1));
        if(limits.size()>10000) limits.entrySet().removeIf(e->e.getValue().window()<window-2);
        if(bucket.requests()>(login?40:500)) return GatewaySecurity.json(exchange,429,"Too many requests. Please try again shortly.");
        exchange.getResponse().getHeaders().set("X-Content-Type-Options","nosniff");
        exchange.getResponse().getHeaders().set("Referrer-Policy","strict-origin-when-cross-origin");
        return chain.filter(exchange);
    }
}
