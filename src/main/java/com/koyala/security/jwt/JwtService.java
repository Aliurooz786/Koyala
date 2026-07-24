package com.koyala.security.jwt;

/**
 * JWT create/parse/validate contract. Implementation arrives in Module M1.
 */
public interface JwtService {

    String createToken(String subject, String role);

    boolean isValid(String token);

    String extractSubject(String token);
}
