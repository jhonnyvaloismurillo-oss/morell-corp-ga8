package co.morell.proveedor.web;

import co.morell.proveedor.service.ProveedorService;
import jakarta.validation.Validator;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra el servlet HTML y reutiliza el servicio existente. */
@Configuration
public class ProveedorWebConfig {
    @Bean
    ServletRegistrationBean<ProveedorServlet> proveedorServlet(
            ProveedorService service, Validator validator) {
        return new ServletRegistrationBean<>(
                new ProveedorServlet(service, validator), "/proveedores");
    }
}
