package io.evently.common;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(String id,String name,String email,String role) {
    public static CurrentUser optional() {
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !(auth.getPrincipal() instanceof Jwt jwt)) return null;
        return new CurrentUser(jwt.getSubject(),jwt.getClaimAsString("name"),jwt.getClaimAsString("email"),jwt.getClaimAsString("role"));
    }
    public static CurrentUser require() { var user=optional(); if(user==null) throw new ApiException(401,"Please sign in to continue.","UNAUTHENTICATED"); return user; }
    public static CurrentUser organizer() { var user=require(); if(!user.role.equals("organizer") && !user.role.equals("admin")) throw new ApiException(403,"An organizer account is required."); return user; }
    public void owns(String organizerId) { if(!id.equals(organizerId) && !role.equals("admin")) throw new ApiException(403,"You can only manage your own events."); }
}
