package com.foodorder.service;

import com.foodorder.domain.Pedido;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComprobanteService {

    private static final Color NARANJA = new Color(255, 90, 54);

    private final MessageSource messageSource;

    // crea el pdf del pedido
    public byte[] crearComprobante(Pedido pedido, Locale locale) {

        var salida = new ByteArrayOutputStream();
        var documento = new Document(PageSize.A5);
        PdfWriter.getInstance(documento, salida);
        documento.open();
        documento.add(new Paragraph("FoodOrder", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, NARANJA)));
        documento.add(new Paragraph(texto("comprobante.titulo", locale) + " #" + pedido.getIdPedido(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
        documento.add(new Paragraph(texto("pedido.fecha", locale) + ": " + pedido.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        documento.add(new Paragraph(texto("pedido.cliente", locale) + ": " + pedido.getUsuario().getNombre()));
        documento.add(new Paragraph(texto("pedido.estado", locale) + ": " + texto("estado." + pedido.getEstado(), locale)));
        documento.add(crearTabla(pedido, locale));
        documento.add(new Paragraph(texto("comprobante.gracias", locale)));
        documento.close();
        return salida.toByteArray();
    }

    // arma la tabla de productos
    private PdfPTable crearTabla(Pedido pedido, Locale locale) {

        var tabla = new PdfPTable(new float[]{5, 2, 3});
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(15);
        tabla.setSpacingAfter(15);
        agregarCelda(tabla, texto("carrito.producto", locale), Element.ALIGN_LEFT, true);
        agregarCelda(tabla, texto("carrito.cantidad", locale), Element.ALIGN_CENTER, true);
        agregarCelda(tabla, texto("carrito.subtotal", locale), Element.ALIGN_RIGHT, true);
        for (var detalle : pedido.getDetalles()) {
            agregarCelda(tabla, detalle.getProducto().getNombre(), Element.ALIGN_LEFT, false);
            agregarCelda(tabla, detalle.getCantidad().toString(), Element.ALIGN_CENTER, false);
            agregarCelda(tabla, moneda(detalle.getSubtotal(), locale), Element.ALIGN_RIGHT, false);
        }
        agregarCelda(tabla, texto("pedido.total", locale), Element.ALIGN_LEFT, true);
        agregarCelda(tabla, "", Element.ALIGN_CENTER, true);
        agregarCelda(tabla, moneda(pedido.getTotal(), locale), Element.ALIGN_RIGHT, true);
        return tabla;
    }

    private void agregarCelda(PdfPTable tabla, String contenido, int alineacion, boolean resaltada) {

        var letra = FontFactory.getFont(FontFactory.HELVETICA, 10, resaltada ? Font.BOLD : Font.NORMAL, resaltada ? Color.WHITE : Color.BLACK);
        var celda = new PdfPCell(new Phrase(contenido, letra));
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(6);
        if (resaltada) {
            celda.setBackgroundColor(NARANJA);
        }
        tabla.addCell(celda);
    }

    // busca el texto en el idioma elegido
    private String texto(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, locale);
    }

    // da formato al precio
    private String moneda(BigDecimal monto, Locale locale) {

        var formato = NumberFormat.getNumberInstance(locale);
        formato.setMinimumFractionDigits(2);
        return "CRC " + formato.format(monto);
    }

}
