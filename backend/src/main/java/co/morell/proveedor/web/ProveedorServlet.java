package co.morell.proveedor.web;

import co.morell.proveedor.entity.Proveedor;
import co.morell.proveedor.service.ProveedorService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import java.io.IOException;
import org.springframework.dao.DataIntegrityViolationException;

/** GET consulta registros; POST procesa el formulario de creación. */
public class ProveedorServlet extends HttpServlet {
    private final ProveedorService service;
    private final Validator validator;
    /**
     * Inyecta el servicio y el validador del formulario.
     * @param service servicio de proveedores
     * @param validator validador de datos
     */
    public ProveedorServlet(ProveedorService service, Validator validator) {
        this.service = service;
        this.validator = validator;
    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        mostrar(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Proveedor proveedor = new Proveedor();
        proveedor.setNit(request.getParameter("nit"));
        proveedor.setRazonSocial(request.getParameter("razonSocial"));
        proveedor.setContacto(request.getParameter("contacto"));
        proveedor.setTelefono(request.getParameter("telefono"));
        proveedor.setCorreo(request.getParameter("correo"));
        proveedor.setDireccion(request.getParameter("direccion"));
        proveedor.setEstado("true".equals(request.getParameter("estado")));
        if (!validator.validate(proveedor).isEmpty()) {
            response.setStatus(400);
            request.setAttribute("mensaje", "Revise los datos del formulario.");
            mostrar(request, response);
            return;
        }
        try {
            service.crear(proveedor);
            // Evita volver a insertar al recargar la página.
            response.sendRedirect(request.getContextPath() + "/proveedores");
        } catch (DataIntegrityViolationException ex) {
            response.setStatus(409);
            request.setAttribute("mensaje", "Conflicto de integridad: revise el NIT.");
            mostrar(request, response);
        }
    }
    private void mostrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("proveedores", service.listar());
        request.getRequestDispatcher("/WEB-INF/jsp/proveedores.jsp")
                .forward(request, response);
    }
}
