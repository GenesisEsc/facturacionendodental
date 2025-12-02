package controllers;

import models.Producto;
import services.ProductoService;
import services.ProductoServiceImpl;
import util.ConexionBDD;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "SvInventario", urlPatterns = {"/SvInventario"})
public class ProductoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null || accion.isEmpty()) {
            accion = "listar";
        }

        try {
            Connection conn = ConexionBDD.getConnection();
            ProductoService service = new ProductoServiceImpl(conn);

            List<Producto> listaProductos = service.listar();
            request.setAttribute("productos", listaProductos);

            switch (accion) {
                case "listar":

                    request.getRequestDispatcher("/WEB-INF/vistas/secretaria/inventario.jsp").forward(request, response);
                    break;

                case "editar":
                    // 1. Buscamos el producto que se quiere editar
                    int idEditar = Integer.parseInt(request.getParameter("id"));
                    Optional<Producto> pEditar = service.porId(idEditar);

                    // 2. Si existe, lo mandamos al JSP para que rellene el formulario
                    if (pEditar.isPresent()) {
                        request.setAttribute("productoEditar", pEditar.get());
                        // 3. Esta variable le dice al JSP: "¡Abre el modal apenas cargues!"
                        request.setAttribute("mostrarModal", true);
                    }
                    request.getRequestDispatcher("/WEB-INF/vistas/secretaria/inventario.jsp").forward(request, response);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    service.eliminar(idEliminar);
                    response.sendRedirect(request.getContextPath() + "/SvInventario?accion=listar");
                    break;

                default:
                    response.sendRedirect(request.getContextPath() + "/SvInventario?accion=listar");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Si hay error (como la llave foránea), redirigimos con un aviso
            response.sendRedirect(request.getContextPath() + "/SvInventario?accion=listar&error=true");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Aquí recibimos los datos del formulario (sea nuevo o edición)
        try {
            Connection conn = ConexionBDD.getConnection();
            ProductoService service = new ProductoServiceImpl(conn);

            String nombre = request.getParameter("nombre");
            String marca = request.getParameter("marca");
            String descripcion = request.getParameter("descripcion");
            BigDecimal precio = new BigDecimal(request.getParameter("precio_venta"));
            int stock = Integer.parseInt(request.getParameter("stock"));
            int stockMinimo = Integer.parseInt(request.getParameter("stock_minimo"));

            // Recuperamos el ID oculto. Si viene vacío o 0, es un producto NUEVO.
            String idStr = request.getParameter("id_producto");
            int id = (idStr == null || idStr.isEmpty()) ? 0 : Integer.parseInt(idStr);

            Producto p = new Producto(id, nombre, marca, descripcion, precio, stock, stockMinimo);
            service.guardar(p);

            response.sendRedirect(request.getContextPath() + "/SvInventario?accion=listar");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/SvInventario?accion=listar&error=true");
        }
    }
}