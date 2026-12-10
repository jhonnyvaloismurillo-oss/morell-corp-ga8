package co.morell.proveedor.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            co.morell.proveedor.auth.service.UsuarioDetailsService usuarios)
            throws Exception {

        http
            .csrf(csrf -> csrf.csrfTokenRepository(
                new HttpSessionCsrfTokenRepository()
            ))

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.GET,
                    "/api/auth/csrf").permitAll()

                .requestMatchers(HttpMethod.POST,
                    "/api/auth/login").permitAll()

                .requestMatchers("/api/auth/me")
                    .authenticated()

                .requestMatchers(HttpMethod.GET,
                    "/api/proveedores",
                    "/api/proveedores/**")
                    .hasAnyRole("ADMINISTRADOR", "EMPLEADO")

                .requestMatchers("/api/proveedores",
                    "/api/proveedores/**")
                    .hasRole("ADMINISTRADOR")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/clientes/**")
                    .hasRole("ADMINISTRADOR")

                .requestMatchers("/api/clientes",
                    "/api/clientes/**")
                    .hasAnyRole("ADMINISTRADOR", "EMPLEADO")

                .requestMatchers("/api/usuarios", "/api/usuarios/**")
                    .hasRole("ADMINISTRADOR")

                // Recursos publicos del frontend React
                .requestMatchers(HttpMethod.GET,
                    "/",
                    "/index.html",
                    "/assets/**",
                    "/clientes",
                    "/usuarios",
                    "/proveedores",
                    "/proveedores/*",
                    "/proveedores/*/*"
                ).permitAll()

                .anyRequest().denyAll()
            )

            .formLogin(form -> form

                .loginProcessingUrl("/api/auth/login")

                .usernameParameter("usuario")

                .passwordParameter("contrasena")

                .successHandler((request, response, authentication) -> {
                    response.setStatus(200);
                    response.setContentType(
                        "application/json;charset=UTF-8");
                    response.getWriter().write(
                        "{\"mensaje\":\"Sesion iniciada\"}");
                })

                .failureHandler((request, response, exception) -> {
                    response.setStatus(401);
                    response.setContentType(
                        "application/json;charset=UTF-8");
                    response.getWriter().write(
                        "{\"error\":\"Credenciales invalidas\"}");
                })
            )

            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler(
                    (request, response, authentication) ->
                        response.setStatus(204))
            )

            .exceptionHandling(errors -> errors

                .authenticationEntryPoint(
                    (request, response, exception) -> {
                        response.setStatus(401);
                        response.setContentType(
                            "application/json;charset=UTF-8");
                        response.getWriter().write(
                            "{\"error\":\"Autenticacion requerida\"}");
                    })

                .accessDeniedHandler(
                    (request, response, exception) -> {
                        response.setStatus(403);
                        response.setContentType(
                            "application/json;charset=UTF-8");
                        response.getWriter().write(
                            "{\"error\":\"Acceso denegado\"}");
                    })
            )

            .requestCache(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionFixation().migrateSession());

        http.addFilterBefore(
            new CuentaActivaFilter(usuarios),
            org.springframework.security.web.access.intercept.AuthorizationFilter.class);

        return http.build();
    }
}
