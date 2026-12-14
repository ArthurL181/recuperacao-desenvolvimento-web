package br.com.exame.gestaoequipamentos.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@Service
public class TokenService {

    private static final String EMISSOR = "gestao-equipamentos-api";
    private static final String PREFIXO_PERFIL = "ROLE_";

    private final SecretKey chave;
    private final long expiracaoMinutos;

    public TokenService(@Value("${jwt.secret}") String segredo,
                        @Value("${jwt.expiracao-minutos}") long expiracaoMinutos) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerarToken(UserDetails usuario) {
        Instant agora = Instant.now();
        String perfil = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(autoridade -> autoridade.replace(PREFIXO_PERFIL, ""))
                .findFirst()
                .orElse(null);

        return Jwts.builder()
                .issuer(EMISSOR)
                .subject(usuario.getUsername())
                .claim("perfil", perfil)
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(expiracaoMinutos, ChronoUnit.MINUTES)))
                .signWith(chave)
                .compact();
    }

    public Optional<String> extrairEmail(String token) {
        try {
            String email = Jwts.parser()
                    .verifyWith(chave)
                    .requireIssuer(EMISSOR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.ofNullable(email);
        } catch (JwtException | IllegalArgumentException excecao) {
            return Optional.empty();
        }
    }
}
