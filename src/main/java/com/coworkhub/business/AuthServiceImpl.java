package com.coworkhub.business;

import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.AuthDtos.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class AuthServiceImpl implements AuthService {
    private final UserAccountRepository accounts;
    private final MemberRepository members;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;
    private final Clock clock;
    public AuthServiceImpl(UserAccountRepository accounts,MemberRepository members,PasswordEncoder encoder,JwtEncoder jwt,Clock clock) {
        this.accounts=accounts;this.members=members;this.encoder=encoder;this.jwt=jwt;this.clock=clock;
    }
    @Override public LoginOutput login(LoginInput input) {
        var a=accounts.findByUsername(input.username()).orElseThrow(()->new BadCredentialsException("Credenciales inválidas"));
        if(!encoder.matches(input.password(),a.getPassword())) throw new BadCredentialsException("Credenciales inválidas");
        var now=clock.instant();
        var claims=JwtClaimsSet.builder().issuer("coworkhub").subject(a.getUsername()).issuedAt(now).expiresAt(now.plusSeconds(3600))
            .claim("roles",List.of(a.getRole().name()));
        if(a.getRole()==Role.MEMBER) claims.claim("miembroId",members.findByUserAccountUsername(a.getUsername())
            .orElseThrow(()->new BadCredentialsException("Cuenta sin miembro")).getId());
        return new LoginOutput(jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims.build())).getTokenValue(),3600);
    }
}
