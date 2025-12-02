package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Cita;
import models.Factura;
import services.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/facturacion")
public class FacturaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Connection conn = (Connection) req.getAttribute("conn");
        // 1. Servicios
        FacturaService service = new FacturaServiceImpl(conn);
        CitaService citaService = new CitaServiceImpl(conn);
        ProductoService prodService = new ProductoServiceImpl(conn);
        ServicioService servicioService = new ServicioServiceImpl(conn);

        // 1. Cargar historial de facturas
        try {
            List<Factura> facturas = service.listar();
            req.setAttribute("facturas", facturas);

            // 2. Aquí deberías descomentar esto cuando tengas el CitaService listo
            // CitaService citaService = new CitaServiceImpl(conn);
            // req.setAttribute("citasPendientes", citaService.listarPendientesDePago());

        } catch (Exception e) {
            req.setAttribute("error", "Error al cargar datos: " + e.getMessage());
        }

        getServletContext().getRequestDispatcher("/WEB-INF/vistas/secretaria/facturacion.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accion = request.getParameter("accion");

        if ("generar".equalsIgnoreCase(accion)) {
            try {
                // 1) datos generales
                int idCita = Integer.parseInt(request.getParameter("id_cita"));
                String identificacion = request.getParameter("identificacion_cliente");
                String nombreCliente = request.getParameter("nombre_cliente_factura");
                String direccion = request.getParameter("direccion_cliente");
                String metodoPago = request.getParameter("metodo_pago");

                // 2) arrays de detalle
                String[] tipos = request.getParameterValues("tipo_item[]"); // o "tipo_item"
                String[] ids = request.getParameterValues("id_item[]");
                String[] cantidades = request.getParameterValues("cantidad[]");
                String[] precios = request.getParameterValues("precio_unitario[]");
                String[] zonas = request.getParameterValues("diente_o_zona[]");

                // Conexión (obtén desde tu pool / util)
                Connection conn = // tu método para obtener conexión
                        // Instanciar services con la conexión
                        services.FacturaServiceImpl FacturaService = new services.FacturaServiceImpl(conn);

                models.Factura factura = new models.Factura();
                factura.setCita(new models.Cita()); factura.getCita().setIdCita(idCita);
                factura.setIdentificacionCliente(identificacion);
                factura.setNombreClienteFactura(nombreCliente);
                factura.setDireccionCliente(direccion);
                factura.setMetodoPago(metodoPago);
                factura.setFechaEmision(java.time.LocalDateTime.now());

                // Armamos lista de detalles
                List<models.DetalleFactura> detalles = new ArrayList<>();
                for (int i = 0; i < tipos.length; i++) {
                    String tipo = tipos[i];
                    int cantidad = Integer.parseInt(cantidades[i]);
                    java.math.BigDecimal precio = new java.math.BigDecimal(precios[i]).setScale(2, java.math.RoundingMode.HALF_UP);

                    models.DetalleFactura d = new models.DetalleFactura();
                    d.setTipoItem(tipo.equalsIgnoreCase("Servicio") ? "Servicio" : "Producto");
                    d.setCantidad(cantidad);
                    d.setPrecioUnitario(precio);
                    d.setSubtotalItem(precio.multiply(new java.math.BigDecimal(cantidad)).setScale(2, java.math.RoundingMode.HALF_UP));
                    if (zonas != null && zonas.length > i) d.setDienteOZona(zonas[i]);

                    // Cargar objeto servicio/producto con id
                    int idItem = Integer.parseInt(ids[i]);
                    if (tipo.equalsIgnoreCase("Servicio")) {
                        models.Servicio s = new models.Servicio();
                        s.setIdServicio(idItem);
                        d.setServicio(s);
                    } else {
                        models.Producto p = new models.Producto();
                        p.setIdProducto(idItem);
                        d.setProducto(p);
                    }
                    detalles.add(d);
                }
                factura.setDetalles(detalles);

                // 3) validar + calcular + guardar mediante service (service usará repos en tx)
                FacturaService.calcularTotales(factura);
                FacturaService.guardar(factura); // asegurate que FacturaServiceImpl.llame al repo que guarda factura+detalles en tx

                // redirect o respuesta
                response.sendRedirect(request.getContextPath() + "/facturacion?success=1&id=" + factura.getIdFactura());
            } catch (Exception e) {
                throw new ServletException(e);
            }
        }
    }
}