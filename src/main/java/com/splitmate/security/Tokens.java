package com.splitmate.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Instant;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
public class Tokens {
    public static final String ISSUER = "splitmate";
    private final JwtEncoder encoder;

    public Tokens(SecretKey secret) {
        encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secret));
    }

    public String issue(UUID id) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(id.toString()).issuer(ISSUER)
                .issuedAt(now).expiresAt(now.plusSeconds(3600)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
