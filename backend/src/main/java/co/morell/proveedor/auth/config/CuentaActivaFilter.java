package co.morell.proveedor.auth.config;

import co.morell.proveedor.auth.service.UsuarioDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashSet;

public class CuentaActivaFilter extends OncePerRequestFilter {

    private final UsuarioDetailsService usuarios;

    public CuentaActivaFilter(UsuarioDetailsService usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        var auth = SecurityContextHolder
            .getContext().getAuthentication();

        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {

            boolean habilitada;

            try {
                var usuario = usuarios.loadUserByUsername(
                    auth.getName());

                habilitada = usuario.isEnabled()
                    && new HashSet<>(usuario.getAuthorities())
                        .equals(new HashSet<>(auth.getAuthorities()));

            } catch (UsernameNotFoundException e) {
                habilitada = false;
            }

            if (!habilitada) {

                new SecurityContextLogoutHandler()
                    .logout(request, response, auth);

                response.setStatus(401);
                response.setContentType(
                    "application/json;charset=UTF-8");

                response.getWriter().write(
                    "{\"error\":\"Sesion invalidada\"}");

                return;
            }
        }

        chain.doFilter(request, response);
    }
}
