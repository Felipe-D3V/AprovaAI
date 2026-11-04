package com.aprovaai.backend.security;

import com.aprovaai.backend.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
        JwtService jwtService,
        CustomUserDetailsService userDetailsService
) {
    this.jwtService = jwtService;
    this.userDetailsService = userDetailsService;
}

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        logger.info(
    "JWT filter: método={}, rota={}, Authorization presente={}",
    request.getMethod(),
    request.getRequestURI(),
    authHeader != null && authHeader.startsWith("Bearer ")
);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);

        try {
            String email = jwtService.extractUsername(jwt);

            if (email != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);

                User user = (User) userDetails;

                Integer tokenVersion =
                        jwtService.extractTokenVersion(jwt);

                boolean validToken = jwtService.isTokenValid(
                        jwt,
                        userDetails.getUsername()
                );

                Integer userTokenVersion = user.getTokenVersion();

                logger.info(
    "JWT diagnóstico: email={}, tokenVersion={}, userTokenVersion={}, validToken={}",
    email,
    tokenVersion,
    userTokenVersion,
    validToken
);

                if (tokenVersion != null
                        && validToken
                        && tokenVersion.equals(userTokenVersion)) {

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                            logger.info(
    "JWT autenticado com sucesso para {}",
    userDetails.getUsername()
);

                } else {
                    logger.warn(
                            "JWT rejeitado: tokenVersion={}, userTokenVersion={}, validToken={}",
                            tokenVersion,
                            userTokenVersion,
                            validToken
                    );
                }
            }

        } catch (Exception e) {
            logger.warn(
                    "Falha na autenticação JWT para {}: {}",
                    request.getRequestURI(),
                    e.getMessage()
            );
        }

        filterChain.doFilter(request, response);
    }
}