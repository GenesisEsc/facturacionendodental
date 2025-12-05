package controllers;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Factura;
import services.FacturaService;
import services.FacturaServiceImpl;

import java.io.IOException;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@WebServlet("/facturacion/pdf")
public class GenerarFacturaPdfServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // 1. Obtener la conexión y el servicio (Igual que en tus otros Servlets)
        Connection conn = (Connection) req.getAttribute("conn");
        FacturaService service = new FacturaServiceImpl(conn);

        // 2. Obtener el ID de la factura desde la URL (ej: /facturacion/pdf?id=5)
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/facturacion?error=ID de factura no proporcionado");
            return;
        }

        try {
            int idFactura = Integer.parseInt(idStr);

            // 3. Buscar la factura en la BDD
            Optional<Factura> oFactura = service.porId(idFactura);

            if (oFactura.isPresent()) {
                Factura factura = oFactura.get();

                // 4. Configurar respuesta PDF
                resp.setContentType("application/pdf");
                resp.setHeader("Content-Disposition", "inline; filename=Factura_" + idFactura + ".pdf");
                // Nota: "inline" abre en el navegador, "attachment" lo descarga directo.

                // 5. Generar el PDF
                generarDocumentoPdf(resp, factura);

            } else {
                resp.sendRedirect(req.getContextPath() + "/facturacion?error=Factura no encontrada");
            }

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/facturacion?error=ID invalido");
        } catch (DocumentException e) {
            throw new IOException("Error al crear el PDF: " + e.getMessage());
        }
    }

    // Método auxiliar para mantener el código limpio
    private void generarDocumentoPdf(HttpServletResponse resp, Factura factura) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, resp.getOutputStream());
        document.open();

        // --- ESTILOS DE FUENTE ---
        Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
        Font subTituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.GRAY);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        Font negritaFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK);

        // --- ENCABEZADO ---
        Paragraph titulo = new Paragraph("CLÍNICA ENDODENTAL", tituloFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("Comprobante de Factura #" + factura.getIdFactura(), subTituloFont);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitulo);
        document.add(new Paragraph(" ")); // Espacio

        // --- DATOS DEL CLIENTE (Tabla invisible para organizar) ---
        PdfPTable datosTable = new PdfPTable(2);
        datosTable.setWidthPercentage(100);
        datosTable.setWidths(new float[]{1, 2}); // Columna 1 pequeña, Columna 2 ancha

        agregarCeldaSinBorde(datosTable, "Cliente:", negritaFont);
        agregarCeldaSinBorde(datosTable, factura.getNombreClienteFactura(), normalFont);

        agregarCeldaSinBorde(datosTable, "RUC/Cédula:", negritaFont);
        agregarCeldaSinBorde(datosTable, factura.getIdentificacionCliente(), normalFont);

        agregarCeldaSinBorde(datosTable, "Dirección:", negritaFont);
        agregarCeldaSinBorde(datosTable, factura.getDireccionCliente() != null ? factura.getDireccionCliente() : "S/N", normalFont);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        agregarCeldaSinBorde(datosTable, "Fecha Emisión:", negritaFont);
        agregarCeldaSinBorde(datosTable, factura.getFechaEmision().format(formatter), normalFont);

        document.add(datosTable);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));

        // --- TABLA DE DETALLES ---
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1, 1, 1}); // Anchos relativos

        // Cabeceras
        agregarCeldaEncabezado(table, "Descripción / Servicio", negritaFont);
        agregarCeldaEncabezado(table, "Cant.", negritaFont);
        agregarCeldaEncabezado(table, "Precio", negritaFont);
        agregarCeldaEncabezado(table, "Total", negritaFont);

        // --- BUCLE PARA ITEMS REALES ---
        if (factura.getDetalles() != null) {
            for (models.DetalleFactura d : factura.getDetalles()) {
                // Determinar nombre (Servicio o Producto)
                String nombreItem = "Item";
                if (d.getServicio() != null && d.getServicio().getNombre() != null) {
                    nombreItem = d.getServicio().getNombre();
                } else if (d.getProducto() != null && d.getProducto().getNombre() != null) {
                    nombreItem = d.getProducto().getNombre();
                } else {
                    nombreItem = d.getTipoItem(); // Fallback
                }

                // Agregar fila
                table.addCell(new Phrase(nombreItem, normalFont));
                table.addCell(new Phrase(String.valueOf(d.getCantidad()), normalFont));
                table.addCell(new Phrase("$" + d.getPrecioUnitario(), normalFont));
                table.addCell(new Phrase("$" + d.getSubtotalItem(), normalFont));
            }
        } else {
            table.addCell(new Phrase("Sin detalles", normalFont));
            table.addCell(new Phrase("-", normalFont));
            table.addCell(new Phrase("-", normalFont));
            table.addCell(new Phrase("-", normalFont));
        }

        document.add(table);
        document.add(new Paragraph(" "));

        // --- TOTALES ---
        PdfPTable totalesTable = new PdfPTable(2);
        totalesTable.setWidthPercentage(40); // Que ocupe menos espacio
        totalesTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

        agregarCeldaTotales(totalesTable, "Subtotal:", negritaFont, "$" + factura.getSubtotal());
        agregarCeldaTotales(totalesTable, "IVA (15%):", negritaFont, "$" + factura.getMontoIva());
        agregarCeldaTotales(totalesTable, "TOTAL:", tituloFont, "$" + factura.getTotalPagar());

        document.add(totalesTable);

        document.close();
    }

    // Métodos helper para no repetir código de estilos de celdas
    private void agregarCeldaSinBorde(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingBottom(5);
        table.addCell(cell);
    }

    private void agregarCeldaEncabezado(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void agregarCeldaTotales(PdfPTable table, String label, Font font, String valor) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, font));
        cellLabel.setBorder(Rectangle.NO_BORDER);
        cellLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cellLabel);

        PdfPCell cellValor = new PdfPCell(new Phrase(valor, font));
        cellValor.setBorder(Rectangle.NO_BORDER);
        cellValor.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cellValor);
    }
}