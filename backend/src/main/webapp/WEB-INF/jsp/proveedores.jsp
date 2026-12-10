<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Morell Corp | Proveedores</title>
<style>body{font:16px system-ui,sans-serif;margin:2rem auto;max-width:1000px;padding:0 1rem;color:#20332a;background:#f4f7f5}form,section{background:white;padding:1.5rem;border:1px solid #d1ded5;border-radius:8px;margin-bottom:1rem}label{display:block;margin:.6rem 0}input:not([type=checkbox]){display:block;width:95%;padding:.5rem;border:1px solid #a9b9ae;border-radius:4px}button{background:#17643b;color:white;border:0;padding:.8rem 1.4rem;border-radius:4px}table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:.6rem;border-bottom:1px solid #ddd}h1{color:#17643b}</style></head><body>
<h1>Morell Corp S.A.S. | Proveedores</h1>
<p>GA7-220501096-AA3-EV01 · Formulario HTML, Servlet y JSP</p>
<c:if test="${not empty mensaje}"><p role="alert"><c:out value="${mensaje}"/></p></c:if>
<form method="post" action="<c:url value='/proveedores'/>">
<h2>Registrar proveedor</h2>
<label>NIT <input name="nit" required maxlength="20"></label>
<label>Razón social <input name="razonSocial" required maxlength="120"></label>
<label>Contacto <input name="contacto" maxlength="100"></label>
<label>Teléfono <input type="tel" name="telefono" maxlength="20" pattern="[+]?[0-9 \(\)\-]*[0-9][0-9 \(\)\-]*" title="Ingrese numeros y separadores telefonicos validos"></label>
<label>Correo <input name="correo" type="email" maxlength="120"></label>
<label>Dirección <input name="direccion" maxlength="180"></label>
<label><input type="checkbox" name="estado" value="true" checked> Activo</label>
<button type="submit">Guardar proveedor</button>
</form>
<section><h2>Proveedores registrados</h2><table><thead><tr><th>ID</th><th>NIT</th><th>Razón social</th><th>Estado</th></tr></thead><tbody>
<c:forEach var="p" items="${proveedores}"><tr><td><c:out value="${p.idProveedor}"/></td><td><c:out value="${p.nit}"/></td><td><c:out value="${p.razonSocial}"/></td><td><c:out value="${p.estado ? 'Activo' : 'Inactivo'}"/></td></tr></c:forEach>
<c:if test="${empty proveedores}"><tr><td colspan="4">Sin proveedores registrados.</td></tr></c:if>
</tbody></table></section></body></html>
