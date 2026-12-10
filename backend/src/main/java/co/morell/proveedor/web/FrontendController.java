package co.morell.proveedor.web;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("prod")
public class FrontendController {

    @GetMapping({
        "/",
        "/clientes",
        "/usuarios",
        "/proveedores",
        "/proveedores/{id}",
        "/proveedores/{id}/{accion}"
    })
    public ResponseEntity<Resource> frontend() {

        Resource index = new ClassPathResource(
            "static/index.html"
        );

        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .cacheControl(CacheControl.noCache())
            .body(index);
    }
}
