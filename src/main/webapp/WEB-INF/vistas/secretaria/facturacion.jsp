<%@ page contentType="text/html;charset=UTF-8" language="java"
         import="java.util.*, models.*, java.math.BigDecimal" %>

<%
    // 1. RECUPERACIÓN DE DATOS DEL SERVLET
    // Usamos validaciones null-safe para evitar errores si las listas vienen vacías
    List<Cita> citasPendientes = (List<Cita>) request.getAttribute("citasPendientes");
    if (citasPendientes == null) citasPendientes = new ArrayList<>();

    List<Servicio> servicios = (List<Servicio>) request.getAttribute("servicios"); // Ojo: Asegúrate que el Servlet envíe "servicios"
    if (servicios == null) servicios = new ArrayList<>();

    List<Producto> productos = (List<Producto>) request.getAttribute("productos"); // Ojo: Asegúrate que el Servlet envíe "productos"
    if (productos == null) productos = new ArrayList<>();

    // Recuperar mensaje de error o éxito si existe
    String error = (String) request.getAttribute("error");
    // recuperar variable de exito para el pdf
    String exito = request.getParameter("exito");
    // Recuperar lista de facturas para el historial (ya lo envía tu Servlet en el doGet)
    List<Factura> historialFacturas = (List<Factura>) request.getAttribute("facturas");
    if (historialFacturas == null) historialFacturas = new ArrayList<>();
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <title>Facturación - EndoDental</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/assets/estilos/Style.css">
</head>

<body>
<div class="dashboard-wrapper">

    <nav class="sidebar">
        <img src="<%=request.getContextPath()%>/assets/img/sinfondo.png" class="sidebar-logo">

        <ul class="sidebar-menu">
            <li><a href="<%=request.getContextPath()%>/SvDashboardSecretaria" class="sidebar-link"><i class="fas fa-home"></i> Inicio</a></li>
            <li><a href="<%=request.getContextPath()%>/SvPacientes?accion=listar" class="sidebar-link"><i class="fas fa-user-injured"></i> Pacientes</a></li>
            <li><a href="<%=request.getContextPath()%>/SvCitas" class="sidebar-link"><i class="fas fa-calendar-alt"></i> Agenda</a></li>
            <li><a href="<%=request.getContextPath()%>/SvFacturacion" class="sidebar-link active"><i class="fas fa-file-invoice"></i> Facturación</a></li>
            <li><a href="<%=request.getContextPath()%>/SvInventario" class="sidebar-link"><i class="fas fa-boxes"></i> Inventario</a></li>
            <li style="margin-top: auto;">
                <a href="<%=request.getContextPath()%>/SvLogout" class="sidebar-link text-danger"><i class="fas fa-sign-out-alt"></i> Salir</a>
            </li>
        </ul>
    </nav>

    <main class="main-content">

        <div class="d-flex justify-content-between align-items-center mb-4">
            <h2 class="fw-bold m-0">Generar Factura</h2>
            <button type="button" class="btn btn-secondary" data-bs-toggle="modal" data-bs-target="#modalHistorial">
                <i class="fas fa-history"></i> Historial de Facturas
            </button>
        </div>

        <% if(error != null) { %>
        <div class="alert alert-danger"><i class="fas fa-exclamation-triangle"></i> <%= error %></div>
        <% } %>

        <% if(exito != null) { %>
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle"></i> <strong>¡Correcto!</strong> La factura se registró exitosamente.
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
        <% } %>

        <form action="<%=request.getContextPath()%>/facturacion" method="POST" id="formFacturaGeneral">
            <input type="hidden" name="accion" value="generar">

            <div class="row">
                <div class="col-md-8">
                    <div class="form-card mb-4">
                        <h5 class="fw-bold mb-3 border-bottom pb-2">Datos de Facturación</h5>

                        <div class="row g-3">
                            <div class="col-md-12">
                                <label class="form-label fw-bold">Cita a Facturar</label>
                                <select name="id_cita" class="form-select" required>
                                    <option disabled selected>Seleccione...</option>
                                    <% for (Cita c : citasPendientes) { %>
                                    <option value="<%=c.getIdCita()%>">
                                        <%=c.getFechaHora()%> - <%=c.getPaciente().getNombres()%> <%=c.getPaciente().getApellidos()%> (<%=c.getMotivo()%>)
                                    </option>
                                    <% } %>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label fw-bold">Identificación</label>
                                <input type="text" name="identificacion_cliente" class="form-control" placeholder="RUC o Cédula" required>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label fw-bold">Nombre Cliente</label>
                                <input type="text" name="nombre_cliente_factura" class="form-control" required>
                            </div>

                            <div class="col-md-12">
                                <label class="form-label fw-bold">Dirección</label>
                                <input type="text" name="direccion_cliente" class="form-control">
                            </div>
                        </div>
                    </div>

                    <div class="custom-table-container">
                        <div class="d-flex justify-content-between mb-3">
                            <h5 class="fw-bold">Detalle de Servicios/Productos</h5>

                            <button type="button" class="btn btn-outline-primary"
                                    data-bs-toggle="modal" data-bs-target="#modalAgregarItem">
                                <i class="fas fa-plus"></i> Agregar Item
                            </button>
                        </div>

                        <table class="table table-custom">
                            <thead>
                            <tr>
                                <th>Tipo</th>
                                <th>Descripción</th>
                                <th>Zona</th>
                                <th>Cant.</th>
                                <th>Precio Unit.</th>
                                <th>Subtotal</th>
                                <th></th> </tr>
                            </thead>
                            <tbody id="listaItems">
                            </tbody>
                        </table>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="stat-card d-block">

                        <h4 class="fw-bold mb-4">Resumen</h4>

                        <div class="d-flex justify-content-between mb-2">
                            <span>Subtotal:</span>
                            <span id="subtotalText" class="fw-bold">$0.00</span>
                            <input type="hidden" name="subtotal" id="inputSubtotal" value="0.00">
                        </div>

                        <div class="d-flex justify-content-between mb-2">
                            <span>IVA 15%:</span>
                            <span id="ivaText" class="fw-bold">$0.00</span>
                            <input type="hidden" name="monto_iva" id="inputIva" value="0.00">
                        </div>

                        <hr>

                        <div class="d-flex justify-content-between mb-4">
                            <span class="fw-bold fs-4">Total:</span>
                            <span class="fw-bold fs-4 text-primary" id="totalText">$0.00</span>
                            <input type="hidden" name="total_pagar" id="inputTotal" value="0.00">
                        </div>

                        <label class="form-label fw-bold">Método de Pago</label>
                        <select name="metodo_pago" class="form-select mb-3" required>
                            <option value="Efectivo">Efectivo</option>
                            <option value="Tarjeta">Tarjeta</option>
                            <option value="Transferencia">Transferencia</option>
                        </select>

                        <button type="submit" class="btn btn-primary w-100 py-3">
                            <i class="fas fa-check-circle me-2"></i> Confirmar y Facturar
                        </button>
                    </div>
                </div>
            </div>
        </form>
    </main>
</div>

<div class="modal fade" id="modalAgregarItem" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">

            <div class="modal-header">
                <h5 class="fw-bold">Agregar Item</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>

            <div class="modal-body">
                <form id="formAgregarItem">
                    <label class="form-label fw-bold">Tipo</label>
                    <div class="d-flex gap-3 mb-3">
                        <label><input type="radio" name="tipo_item" value="Servicio" checked onclick="toggleTipo()"> Servicio</label>
                        <label><input type="radio" name="tipo_item" value="Producto" onclick="toggleTipo()"> Producto</label>
                    </div>

                    <label class="form-label fw-bold">Descripción</label>
                    <select name="id_item" id="selectItem" class="form-select mb-3" required onchange="actualizarPrecioModal()">
                        <option disabled selected value="">Seleccione...</option>

                        <optgroup label="Servicios" id="groupServicios">
                            <% for (Servicio s : servicios) { %>
                            <option value="<%=s.getIdServicio()%>" data-tipo="Servicio" data-precio="<%=s.getPrecioBase()%>">
                                <%=s.getNombre()%>
                            </option>
                            <% } %>
                        </optgroup>

                        <optgroup label="Productos" id="groupProductos" style="display:none;">
                            <% for (Producto p : productos) { %>
                            <option value="<%=p.getIdProducto()%>" data-tipo="Producto" data-precio="<%=p.getPrecioVenta()%>">
                                <%=p.getNombre()%>
                            </option>
                            <% } %>
                        </optgroup>
                    </select>

                    <label class="form-label fw-bold">Diente / Zona</label>
                    <input type="text" class="form-control mb-3" name="diente_o_zona" placeholder="Ej. Muela 18">

                    <div class="row">
                        <div class="col-6">
                            <label class="form-label fw-bold">Cantidad</label>
                            <input type="number" min="1" class="form-control mb-3" name="cantidad" value="1" onchange="calcularSubtotalModal()">
                        </div>
                        <div class="col-6">
                            <label class="form-label fw-bold">Precio Unit.</label>
                            <input type="number" step="0.01" class="form-control mb-3" name="precio_unitario" id="inputPrecio" placeholder="0.00">
                        </div>
                    </div>
                </form>

                <button class="btn btn-primary w-100" id="btnAgregarItem" type="button">Agregar a la lista</button>
            </div>

        </div>
    </div>
</div>
<div class="modal fade" id="modalHistorial" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-lg">
        <div class="modal-content">
            <div class="modal-header bg-secondary text-white">
                <h5 class="modal-title fw-bold"><i class="fas fa-history"></i> Historial de Facturas</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <div class="table-responsive">
                    <table class="table table-hover table-bordered">
                        <thead class="table-light">
                        <tr>
                            <th>#</th>
                            <th>Fecha</th>
                            <th>Cliente</th>
                            <th>Total</th>
                            <th>PDF</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% if (historialFacturas.isEmpty()) { %>
                        <tr><td colspan="5" class="text-center">No hay facturas registradas.</td></tr>
                        <% } else {
                            for(Factura f : historialFacturas) { %>
                        <tr>
                            <td><%= f.getIdFactura() %></td>
                            <td><%= f.getFechaEmision().toLocalDate() %> <%= f.getFechaEmision().toLocalTime().toString().substring(0,5) %></td>
                            <td><%= f.getNombreClienteFactura() %></td>
                            <td class="fw-bold text-success">$<%= f.getTotalPagar() %></td>
                            <td class="text-center">
                                <a href="<%=request.getContextPath()%>/facturacion/pdf?id=<%=f.getIdFactura()%>"
                                   target="_blank"
                                   class="btn btn-sm btn-danger"
                                   title="Descargar PDF">
                                    <i class="fas fa-file-pdf"></i>
                                </a>
                            </td>
                        </tr>
                        <% } } %>
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

<script>
    const tabla = document.getElementById("listaItems");
    const btnAgregar = document.getElementById("btnAgregarItem");

    // Variables para totales globales
    let subtotalGlobal = 0;

    // 1. Filtrar Select según Radio Button (Visual)
    function toggleTipo() {
        const tipo = document.querySelector('input[name="tipo_item"]:checked').value;
        const groupServ = document.getElementById("groupServicios");
        const groupProd = document.getElementById("groupProductos");
        const select = document.getElementById("selectItem");

        select.value = ""; // Resetear selección
        document.getElementById("inputPrecio").value = ""; // Resetear precio

        if(tipo === "Servicio") {
            groupServ.style.display = "block";
            groupProd.style.display = "none";
        } else {
            groupServ.style.display = "none";
            groupProd.style.display = "block";
        }
    }

    // 2. Auto-rellenar precio al seleccionar item
    function actualizarPrecioModal() {
        const select = document.getElementById("selectItem");
        const option = select.options[select.selectedIndex];
        const precio = option.getAttribute("data-precio");
        if(precio) {
            document.getElementById("inputPrecio").value = parseFloat(precio).toFixed(2);
        }
    }

    // 3. Agregar fila a la tabla y actualizar hidden inputs
    btnAgregar.addEventListener("click", () => {
        const f = document.getElementById("formAgregarItem");

        // Validaciones simples
        if (f.id_item.value.trim() === "" || f.cantidad.value <= 0 || f.precio_unitario.value.trim() === "") {
            alert("Por favor complete todos los datos del item.");
            return;
        }

        const tipo = f.tipo_item.value; // "Servicio" o "Producto"
        const idItem = f.id_item.value;
        const desc = f.id_item.options[f.id_item.selectedIndex].text.trim();
        const zona = f.diente_o_zona.value || "-";
        const cantidad = parseFloat(f.cantidad.value);
        const precio = parseFloat(f.precio_unitario.value).toFixed(2);
        const subtotal = (cantidad * precio).toFixed(2);

        // Crear fila visual
        const tr = document.createElement("tr");
        tr.innerHTML =
            '<td>' + tipo + '</td>' +
            '<td>' + desc + '</td>' +
            '<td>' + zona + '</td>' +
            '<td>' + cantidad + '</td>' +
            '<td>$' + precio + '</td>' +
            '<td>$' + subtotal + '</td>' +
            '<td>' +
            '<button type="button" class="btn btn-sm btn-danger" onclick="eliminarFila(this, ' + subtotal + ')">' +
            '<i class="fas fa-times"></i>' +
            '</button>' +
            // INPUTS OCULTOS CONCATENADOS CORRECTAMENTE
            '<input type="hidden" name="detalle_tipo" value="' + tipo + '">' +
            '<input type="hidden" name="detalle_id" value="' + idItem + '">' +
            '<input type="hidden" name="detalle_cantidad" value="' + cantidad + '">' +
            '<input type="hidden" name="detalle_precio" value="' + precio + '">' +
            '<input type="hidden" name="detalle_zona" value="' + zona + '">' +
            '</td>';

        tabla.appendChild(tr);

        // Actualizar totales generales
        actualizarTotales(parseFloat(subtotal));

        // Limpiar y cerrar
        f.reset();
        bootstrap.Modal.getInstance(document.getElementById("modalAgregarItem")).hide();
    });

    // 4. Calcular y mostrar totales en el Resumen
    function actualizarTotales(monto) {
        subtotalGlobal += monto;

        const iva = subtotalGlobal * 0.15;
        const total = subtotalGlobal + iva;

        // Visual
        document.getElementById("subtotalText").innerText = "$" + subtotalGlobal.toFixed(2);
        document.getElementById("ivaText").innerText = "$" + iva.toFixed(2);
        document.getElementById("totalText").innerText = "$" + total.toFixed(2);

        // Inputs Hidden (Lo que se envía al Servlet)
        document.getElementById("inputSubtotal").value = subtotalGlobal.toFixed(2);
        document.getElementById("inputIva").value = iva.toFixed(2);
        document.getElementById("inputTotal").value = total.toFixed(2);
    }

    // 5. Eliminar fila
    window.eliminarFila = function(btn, monto) {
        btn.closest("tr").remove();
        actualizarTotales(-monto); // Restar del total
    }
</script>

</body>
</html>