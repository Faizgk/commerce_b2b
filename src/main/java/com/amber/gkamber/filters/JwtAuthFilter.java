package com.amber.gkamber.filters;

import com.amber.gkamber.models.UserModel;
import com.amber.gkamber.services.indirectServices.UserAuthServiceImpl;
import com.amber.gkamber.utils.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final UserAuthServiceImpl userService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        log.debug("current request uri : {}", request.getRequestURI());

        if(authHeader !=null && authHeader.startsWith("Bearer ")) {

            String jwtToken = authHeader.substring(7);

            if (!jwtUtil.validateToken(jwtToken)) {
                throw new RuntimeException("Invalid Token");
            }

            Long userId = jwtUtil.extractUserId(jwtToken);
            Optional<UserModel> userModelOpt = userService.getUser(userId);

            if (userModelOpt.isEmpty()) {
                response.sendError(400, "User not found");
                return;
            }

            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(userModelOpt.get(), null, new ArrayList<>());

            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);

        }

        filterChain.doFilter(request, response);

    }

}
