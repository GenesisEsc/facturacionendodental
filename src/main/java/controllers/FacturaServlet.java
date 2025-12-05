package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.*;
import services.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/facturacion")
public class FacturaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Connection conn = (Connection) req.getAttribute("conn");

        FacturaService facturaService = new FacturaServiceImpl(conn);
        CitaService citaService = new CitaServiceImpl(conn);
        ServicioService servicioService = new ServicioServiceImpl(conn);
        ProductoService productoService = new ProductoServiceImpl(conn);

        try {
            // FACTURAS
            List<Factura> facturas = facturaService.listar();
            req.setAttribute("facturas", facturas);

            // TODAS LAS CITAS
            List<Cita> citasPendientes = citaService.listarPendientesDeFacturacion();
            req.setAttribute("citasPendientes", citasPendientes);

            // TODOS LOS SERVICIOS
            List<Servicio> servicios = servicioService.listar();
            req.setAttribute("servicios", servicios);

            // TODOS LOS PRODUCTOS
            List<Producto> productos = productoService.listar();
            req.setAttribute("productos", productos);

        } catch (Exception e) {
            req.setAttribute("error", "Error cargando datos: " + e.getMessage());
        }

        getServletContext().getRequestDispatcher(
                "/WEB-INF/vistas/secretaria/facturacion.jsp"
        ).forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (!"generar".equalsIgnoreCase(accion)) {
            response.sendRedirect(request.getContextPath() + "/facturacion");
            return;
        }

        try {
            Connection conn = (Connection) request.getAttribute("conn");
            FacturaService facturaService = new FacturaServiceImpl(conn);

            // 2) Datos de Cabecera
            int idCita = Integer.parseInt(request.getParameter("id_cita"));
            String identificacion = request.getParameter("identificacion_cliente");
            String nombreCliente = request.getParameter("nombre_cliente_factura");
            String direccion = request.getParameter("direccion_cliente");
            String metodoPago = request.getParameter("metodo_pago");

            // 3) Arrays de detalles (USANDO LOS NUEVOS NOMBRES)
            String[] tipos = request.getParameterValues("detalle_tipo");
            String[] ids = request.getParameterValues("detalle_id");
            String[] cantidades = request.getParameterValues("detalle_cantidad");
            String[] precios = request.getParameterValues("detalle_precio");
            String[] zonas = request.getParameterValues("detalle_zona");

            // DEBUG: Ver qué llega realmente
            System.out.println("--- DEBUG NUEVO ---");
            System.out.println("Tipos: " + (tipos != null ? tipos.length : "null"));
            System.out.println("IDs: " + (ids != null ? ids.length : "null"));
            System.out.println("Cantidades: " + (cantidades != null ? cantidades.length : "null"));

            // VALIDACIÓN ESTRICTA
            if (tipos == null || ids == null || cantidades == null || precios == null || ids.length == 0) {
                throw new ServletException("Error: Faltan datos de los items. Revise la consola del servidor.");
            }

            // --- DEBUG EN CONSOLA (Revisa esto en el log de tu servidor) ---
            System.out.println("--- INICIO DEBUG FACTURA ---");
            System.out.println("Tipos recibidos: " + (tipos != null ? tipos.length : "NULL"));
            if (tipos != null) {
                for (int i = 0; i < tipos.length; i++) {
                    System.out.println("Item " + i + ": " + tipos[i] + " - ID: " + ids[i]);
                }
            }
            System.out.println("--- FIN DEBUG FACTURA ---");

            // Validación: Si tipos es null o vacío, lanzar error
            if (tipos == null || ids == null || cantidades == null || precios == null || ids.length == 0) {
                throw new ServletException("La factura debe tener al menos un item válido. (Lista vacía recibida)");
            }

            Factura factura = new Factura();
            Cita c = new Cita();
            c.setIdCita(idCita);
            factura.setCita(c);
            factura.setIdentificacionCliente(identificacion);
            factura.setNombreClienteFactura(nombreCliente);
            factura.setDireccionCliente(direccion);
            factura.setMetodoPago(metodoPago);
            factura.setFechaEmision(LocalDateTime.now());

            List<DetalleFactura> detalles = new ArrayList<>();

            for (int i = 0; i < tipos.length; i++) {
                // Protección contra valores vacíos si el array trae basura
                if (ids[i] == null || ids[i].trim().isEmpty()) continue;

                DetalleFactura d = new DetalleFactura();
                String tipo = tipos[i];
                int cantidad = Integer.parseInt(cantidades[i]);
                BigDecimal precio = new BigDecimal(precios[i]).setScale(2, RoundingMode.HALF_UP);
                int idItem = Integer.parseInt(ids[i]);
                String zona = (zonas != null && i < zonas.length) ? zonas[i] : "-";

                d.setTipoItem(tipo);
                d.setCantidad(cantidad);
                d.setPrecioUnitario(precio);
                d.setDienteOZona(zona);

                // Calculamos subtotal línea
                BigDecimal subtotalLinea = precio.multiply(new BigDecimal(cantidad)).setScale(2, RoundingMode.HALF_UP);
                d.setSubtotalItem(subtotalLinea);

                if (tipo.equalsIgnoreCase("Servicio")) {
                    Servicio s = new Servicio();
                    s.setIdServicio(idItem);
                    d.setServicio(s);
                } else {
                    Producto p = new Producto();
                    p.setIdProducto(idItem);
                    d.setProducto(p);
                }
                detalles.add(d);
            }

            // Asignamos detalles y guardamos
            factura.setDetalles(detalles);

            // IMPORTANTE: El Service calcula los totales basándose en esta lista
            int idFactura = facturaService.guardar(factura);

            response.sendRedirect(request.getContextPath() + "/facturacion?exito=true&id=" + idFactura);

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Error generando factura: " + e.getMessage(), e);
        }
    }
}