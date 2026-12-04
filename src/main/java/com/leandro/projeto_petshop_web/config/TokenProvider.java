package com.leandro.projeto_petshop_web.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class TokenProvider {
    @Value("${jwt.expiration}")
    private long expirationTime;

    @Value("${jwt.key}")
    private String key;


    //gerar um token
    public String gerarToken(Authentication authentication) {
        UserDetails user = (UserDetails) authentication.getPrincipal();
        return buildToken(user.getUsername());
    }

    private String buildToken(String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationTime);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }

    //validar token
    public boolean isTokenValid(String token) {
        try{
            getClaims(token);
            return true;
        }catch (Exception e) {
            return false;
        }
    }

    private Claims getClaims(String token){
        //validar assinatura do token
        //validar expiracao do token
        return Jwts.parser()
                .verifyWith(getSigningKey())//Verifica a assinatura do token
                .build()
                .parseSignedClaims(token)//Verifica se ja foi expirado
                .getPayload();
    }

    //extrair informacoes do token
    public String getUsername(String token){
        return getClaims(token).getSubject();
    }
}
