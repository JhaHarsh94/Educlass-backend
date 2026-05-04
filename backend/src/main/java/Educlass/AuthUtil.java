package Educlass;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import io.jsonwebtoken.Claims;

@Slf4j
@Component
public class AuthUtil {

    @Value("${jwt.secrate_key}")
    private String secrateKey;

    public SecretKey getSecrateKey() {
        return Keys.hmacShaKeyFor(secrateKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>(); // data that you want to embedded inside the token
        Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
        log.info("user object ma jo mana role diya as number usko user ka object ma map karka dak rahia ha ke kon sa role ha or token ma us role ko put kra rahia ha is class ma  ");
        
        // jwt stores in json or json set ,hashset ya kisi bhi aasa vasa data strecture ko storenahi karta ha bo array, string,number store karta ha ise liya user ka authorities vala set ko list ma convert kra diya ha 
        List<String> roleStrings = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("roles", roleStrings);
        return Jwts.builder()
                .setSubject(user.getUsername())
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // onw hour validity
                .signWith(getSecrateKey())
                .compact();
    }

    private Claims extractAllClaims(String token) {
        // Yeh line signature (jaali token) ko automatically validate karti hai.
        // Agar token galat hai toh yeh Exception throw karega.
        return Jwts.parserBuilder()
                .setSigningKey(getSecrateKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Check karta hai ki token expire ho gaya hai ya nahi.
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            // 1. Username match karein
            // 2. Expiry check karein
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (Exception e) {
            // Agar token parse nahi hota (invalid signature, corrupt, etc.)
            // toh extractUsername/extractAllClaims exception throw karega,
            // aur hum false return karenge.
            log.warn("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }




    public String extractUsername(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecrateKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        System.out.println((String) claims.get("username") + " in AuthUtil class");
        return (String) claims.get("username");
    }

    public List<String> extractRoles(String token) {
    Claims claims = Jwts.parserBuilder()
        .setSigningKey(getSecrateKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
    
    // JWT roles are often stored as an array/List. 
    // You cast it to List<String> instead of just String.
    log.info("extracting roles from token");
    List<String> roles = (List<String>) claims.get("roles");
    
    System.out.println(roles + " in AuthUtil class (roles)");
    
    // Handle null or empty list case if necessary
    return roles;
   }

   



}
