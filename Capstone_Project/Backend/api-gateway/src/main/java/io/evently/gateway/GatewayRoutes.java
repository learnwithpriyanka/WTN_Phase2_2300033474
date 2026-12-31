package io.evently.gateway;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;

@Configuration
public class GatewayRoutes {
    @Bean RouteLocator routes(RouteLocatorBuilder builder,Environment env) {
        return builder.routes()
                .route("AuthService",r->r.path("/api/auth/**").uri(env.getRequiredProperty("app.services.auth")))
                .route("EventService",r->r.path("/api/events","/api/events/**","/api/categories","/api/categories/**").uri(env.getRequiredProperty("app.services.event")))
                .route("OrganizerService",r->r.path("/api/organizer/**").uri(env.getRequiredProperty("app.services.organizer")))
                .route("TicketService",r->r.path("/api/bookings","/api/bookings/**").uri(env.getRequiredProperty("app.services.ticket")))
                .route("PaymentService",r->r.path("/api/payments","/api/payments/**").uri(env.getRequiredProperty("app.services.payment")))
                .route("CheckInService",r->r.path("/api/checkins","/api/checkins/**").uri(env.getRequiredProperty("app.services.checkin")))
                .route("NotificationService",r->r.path("/api/notifications","/api/notifications/**").uri(env.getRequiredProperty("app.services.notification"))).build();
    }
    @Bean GlobalFilter relayValidatedToken() { return new ValidatedTokenRelay(); }
    private static class ValidatedTokenRelay implements GlobalFilter,Ordered {
        // Run before the Netty routing filter reads the downstream headers.
        @Override public int getOrder() { return -10; }
        @Override public reactor.core.publisher.Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange,org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
            String token=GatewaySecurity.bearer(exchange);
            var request=exchange.getRequest().mutate().headers(headers->{
                headers.remove("X-Service-Key");headers.remove("X-User-Id");headers.remove("X-User-Role");
                if(token!=null && !GatewaySecurity.publicAuth(exchange.getRequest().getPath().value())) headers.setBearerAuth(token);
                else headers.remove(HttpHeaders.AUTHORIZATION);
            }).build();return chain.filter(exchange.mutate().request(request).build());
        }
    }
}
