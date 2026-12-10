package co.morell.proveedor.auth.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
            "token", token.getToken(),
            "headerName", token.getHeaderName(),
            "parameterName", token.getParameterName()
        );
    }

    @GetMapping("/me")
    public Map<String, Object> usuario(Authentication auth) {

        return Map.of(
            "usuario", auth.getName(),
            "roles", auth.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList()
        );
    }
}
