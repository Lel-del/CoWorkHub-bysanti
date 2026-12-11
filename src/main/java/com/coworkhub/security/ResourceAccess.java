package com.coworkhub.security;
import com.coworkhub.persistence.repository.BookingRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("resourceAccess")
public class ResourceAccess {
    private final BookingRepository bookings;
    public ResourceAccess(BookingRepository bookings){this.bookings=bookings;}
    public boolean member(Authentication auth, Long id) {
        if(auth==null || id==null) return false;
        if(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_RECEPTIONIST"))) return true;
        return auth instanceof JwtAuthenticationToken token && id.equals(memberId(token.getToken()));
    }
    public static Long memberId(org.springframework.security.oauth2.jwt.Jwt jwt) {
        Object value=jwt.getClaim("miembroId");
        return value instanceof Number n ? n.longValue() : null;
    }
    public boolean booking(Authentication auth,Long id) {
        if(auth==null || id==null) return false;
        if(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_RECEPTIONIST"))) return true;
        if(!(auth instanceof JwtAuthenticationToken token)) return false;
        Long memberId=memberId(token.getToken());
        return memberId!=null && bookings.existsByIdAndMemberId(id,memberId);
    }
}

