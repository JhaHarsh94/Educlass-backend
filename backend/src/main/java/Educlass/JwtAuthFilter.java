package Educlass;


import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private UserRepo ur;

    @Override // har request par aak bar execute hoga check karega ke request but in this method we have not specify anything to do for public API any work for public api 
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        final String requestTokenHeader= request.getHeader("Authorization");
        log.info("i am inside the jwtAuthFilter now");
        // if request ka sath token nahi ha to usko aaga pass kar do request ko controller par bhaj do
        if(requestTokenHeader == null || !(requestTokenHeader.startsWith("Bearer "))){
            
            log.info("not getting token with request in jwtAuthFilter");
            filterChain.doFilter(request, response);// it passes the request with
            // out checking the token
            return;
        }
        log.info("extracting name from token");
        // if token is present then fetch the username from the token 
        String jwtToken = requestTokenHeader.substring(7);
        String username = "";
        try {
            username = authUtil.extractUsername(jwtToken);
        } catch (Exception e) {
            // Agar token expired hai ya signature galat hai, toh extractUsername fail ho jaayega
            log.warn("JWT token extraction failed (expired or invalid): {}", e.getMessage());
        }

        // SecurityContextHolder.getContext().getAuthentication() == null this line means ke jo token mila ha ussa kio bhi authenticated nahi ha means
        // SecurityContext hold an authenticated user
        if(requestTokenHeader != null &&  SecurityContextHolder.getContext().getAuthentication() == null){
            User user = ur.getUserByUserName(username);
            System.out.println(user+" in jwtAuthFilter class");
            if(user!=null && authUtil.validateToken(jwtToken, user)){
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                        user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);


            }
            else{
                log.warn("Token validation failed in do filter", user);
            }
        }            
        
        filterChain.doFilter(request, response); // filter chain ko continue karega
    }

}