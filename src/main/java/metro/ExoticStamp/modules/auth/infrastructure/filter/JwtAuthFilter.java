package metro.ExoticStamp.modules.auth.infrastructure.filter;

import metro.ExoticStamp.modules.auth.infrastructure.jwt.JwtProvider;
import metro.ExoticStamp.modules.rbac.application.RoleQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtProvider jwtProvider;
    private final UserDetailsService userDetailsService;
    private final RoleQueryService roleQueryService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(BEARER_PREFIX.length());

        try {
            var userId = jwtProvider.extractUserId(token);
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(userId.toString());
                if (jwtProvider.isTokenValid(token)) {
                    Collection<? extends GrantedAuthority> authorities =
                            resolveAuthoritiesFromDb(userId);
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    authorities
                            );
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            log.debug("[JwtAuthFilter] token processing failed err={}", e.getMessage());
        }

        chain.doFilter(request, response);
    }

    /**
     * DB stores role codes like {@code ADMIN}; {@code @PreAuthorize("hasRole('ADMIN')")} expects
     * {@code ROLE_ADMIN} in the security context.
     */
    private List<GrantedAuthority> resolveAuthoritiesFromDb(UUID userId) {
        return roleQueryService.getRoleNamesByUserId(userId).stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(this::toGrantedAuthority)
                .collect(Collectors.toList());
    }

    private GrantedAuthority toGrantedAuthority(String roleName) {
        if (roleName.startsWith(ROLE_PREFIX)) {
            return new SimpleGrantedAuthority(roleName);
        }
        return new SimpleGrantedAuthority(ROLE_PREFIX + roleName);
    }
}

