package co.morell.proveedor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/** Punto de entrada del módulo web de proveedores. */
@SpringBootApplication
public class ProveedorApplication {
    /**
     * Inicia la aplicación Spring Boot.
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {
        SpringApplication.run(ProveedorApplication.class, args);
    }
}
