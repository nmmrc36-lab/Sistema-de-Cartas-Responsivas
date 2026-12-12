package cartas_responsivas_api.service;

import cartas_responsivas_api.model.EquipoItem;
import cartas_responsivas_api.model.ResponsivaComputo;
import cartas_responsivas_api.model.ResponsivaMovil;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfGeneratorService {

    private static final Color NAVY = new Color(15, 41, 74);
    private static final Color SUB_BG = new Color(241, 245, 249);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Font FONT_BRAND = new Font(Font.HELVETICA, 12, Font.BOLD, NAVY);
    private static final Font FONT_TITLE = new Font(Font.HELVETICA, 13, Font.BOLD, NAVY);
    private static final Font FONT_TH = new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE);
    private static final Font FONT_LABEL = new Font(Font.HELVETICA, 8, Font.BOLD, NAVY);
    private static final Font FONT_TEXT = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, Color.BLACK);
    private static final Font FONT_BOLD = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.BLACK);
    private static final Font FONT_LEGAL = new Font(Font.HELVETICA, 7.6f, Font.NORMAL, Color.BLACK);

    public byte[] generarPdfComputo(ResponsivaComputo r) {
        return generarPdfComputoLote(List.of(r));
    }

    public byte[] generarPdfComputoLote(List<ResponsivaComputo> lista) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.LETTER, 28, 28, 24, 24);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            doc.open();

            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) doc.newPage();
                escribirPaginaComputo(doc, writer, lista.get(i));
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF de Equipo de Cómputo", e);
        }
    }

    public byte[] generarPdfMovil(ResponsivaMovil m) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.LETTER, 28, 28, 24, 24);
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            doc.open();

            PdfPTable header = new PdfPTable(new float[]{30f, 46f, 24f});
            header.setWidthPercentage(100);
            header.setSpacingAfter(8);

            header.addCell(createBrandHeaderCell(writer));

            Paragraph pCenter = new Paragraph();
            pCenter.setAlignment(Element.ALIGN_CENTER);
            pCenter.add(new Chunk("DIRECCION DE SISTEMAS\n", FONT_TITLE));
            pCenter.add(new Chunk("Por medio de la presente, el área de Sistemas hace entrega del siguiente equipo de telefonía móvil:", FONT_TEXT));
            PdfPCell cCenter = new PdfPCell(pCenter);
            cCenter.setHorizontalAlignment(Element.ALIGN_CENTER);
            cCenter.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cCenter.setPadding(8);
            header.addCell(cCenter);

            String fechaStr = m.getFechaEntrega() != null ? m.getFechaEntrega().format(DATE_FMT) : "";
            PdfPCell cFecha = new PdfPCell(new Phrase("FECHA:\n\n" + fechaStr, FONT_BOLD));
            cFecha.setPadding(8);
            cFecha.setHorizontalAlignment(Element.ALIGN_CENTER);
            header.addCell(cFecha);
            doc.add(header);

            PdfPTable tInfo = new PdfPTable(new float[]{20f, 30f, 20f, 30f});
            tInfo.setWidthPercentage(100);
            tInfo.setSpacingAfter(7);
            addHeaderCell(tInfo, "Datos del Equipo Móvil y Plan", 4);

            addLabelCell(tInfo, "Compañía:");
            addValueCell(tInfo, m.getCompania(), true);
            addLabelCell(tInfo, "Teléfono:");
            addValueCell(tInfo, m.getNumeroTelefono(), true);

            addLabelCell(tInfo, "Marca:");
            addValueCell(tInfo, m.getMarca(), false);
            addLabelCell(tInfo, "ID Equipo:");
            addValueCell(tInfo, m.getIdEquipo(), false);

            addLabelCell(tInfo, "Modelo:");
            addValueCell(tInfo, m.getModelo(), false);
            addLabelCell(tInfo, "SIM (ICCID):");
            addValueCell(tInfo, m.getSim(), false);

            addLabelCell(tInfo, "No. Serie:");
            addValueCell(tInfo, m.getSerie(), false);
            addLabelCell(tInfo, "IMEI:");
            addValueCell(tInfo, m.getImei(), true);

            addLabelCell(tInfo, "Plan asignado:");
            addValueCell(tInfo, m.getPlanAsignado(), false);
            addLabelCell(tInfo, "Fecha entrega:");
            addValueCell(tInfo, fechaStr, false);

            addLabelCell(tInfo, "Características:");
            PdfPCell cPlanDesc = new PdfPCell(new Phrase(nvl(m.getCaracteristicasPlan()), FONT_TEXT));
            cPlanDesc.setColspan(3);
            cPlanDesc.setPadding(4);
            tInfo.addCell(cPlanDesc);
            doc.add(tInfo);

            PdfPTable tAcc = new PdfPTable(new float[]{35f, 15f, 35f, 15f});
            tAcc.setWidthPercentage(100);
            tAcc.setSpacingAfter(7);
            addHeaderCell(tAcc, "Accesorios Entregados", 4);
            addLabelCell(tAcc, "Batería Original");
            addValueCenter(tAcc, m.isBateriaOriginal() ? "X" : "");
            addLabelCell(tAcc, "Cargador USB");
            addValueCenter(tAcc, m.isCargadorUsb() ? "X" : "");

            addLabelCell(tAcc, "Documentación");
            addValueCenter(tAcc, m.isDocumentacion() ? "X" : "");
            addLabelCell(tAcc, "Funda");
            addValueCenter(tAcc, m.isFunda() ? "X" : "");

            addLabelCell(tAcc, "Audífonos");
            addValueCenter(tAcc, m.isAudifonos() ? "X" : "");
            addLabelCell(tAcc, "");
            addValueCenter(tAcc, "");
            doc.add(tAcc);

            PdfPTable tEmp = new PdfPTable(new float[]{18f, 32f, 18f, 32f});
            tEmp.setWidthPercentage(100);
            tEmp.setSpacingAfter(7);
            addHeaderCell(tEmp, "Datos del Empleado", 4);
            addLabelCell(tEmp, "Nombre:");
            addValueCell(tEmp, m.getNombreEmpleado(), true);
            addLabelCell(tEmp, "No. Empleado:");
            addValueCell(tEmp, m.getNumeroEmpleado(), false);

            addLabelCell(tEmp, "Departamento:");
            addValueCell(tEmp, m.getDepartamento(), false);
            addLabelCell(tEmp, "Puesto:");
            addValueCell(tEmp, m.getPuesto(), false);

            addLabelCell(tEmp, "Jefe directo:");
            PdfPCell cJefe = new PdfPCell(new Phrase(nvl(m.getJefeDirecto()), FONT_TEXT));
            cJefe.setColspan(3);
            cJefe.setPadding(4);
            tEmp.addCell(cJefe);
            doc.add(tEmp);

            PdfPTable tObs = new PdfPTable(1);
            tObs.setWidthPercentage(100);
            tObs.setSpacingAfter(6);
            addHeaderCell(tObs, "Comentarios:", 1);
            PdfPCell cObs = new PdfPCell(new Phrase(nvl(m.getComentarios()), FONT_TEXT));
            cObs.setMinimumHeight(24);
            cObs.setPadding(5);
            tObs.addCell(cObs);
            doc.add(tObs);

            // Contenedor inferior anclado hasta el margen inferior de la hoja Carta
            float usableHeight = doc.getPageSize().getHeight() - doc.topMargin() - doc.bottomMargin();
            float currentY = writer.getVerticalPosition(true);
            float remainingSpace = Math.max(0f, currentY - doc.bottomMargin());

            PdfPTable tBottom = new PdfPTable(1);
            tBottom.setWidthPercentage(100);
            tBottom.setKeepTogether(true);

            PdfPCell cLegal = new PdfPCell(buildOriginalLegalParagraph());
            cLegal.setPadding(7);
            cLegal.setBorder(Rectangle.BOX);
            tBottom.addCell(cLegal);

            PdfPCell cSpacer = new PdfPCell(new Phrase(" "));
            cSpacer.setBorder(Rectangle.NO_BORDER);
            cSpacer.setFixedHeight(8f);
            tBottom.addCell(cSpacer);

            PdfPTable tSign = new PdfPTable(2);
            tSign.setWidthPercentage(100);
            addHeaderCellCenter(tSign, "Sistemas");
            addHeaderCellCenter(tSign, "Usuario");

            tSign.addCell(createSignatureCell("Sistemas"));
            tSign.addCell(createSignatureCell(nvl(m.getNombreEmpleado())));

            PdfPCell cSignWrapper = new PdfPCell(tSign);
            cSignWrapper.setBorder(Rectangle.NO_BORDER);
            cSignWrapper.setPadding(0);
            tBottom.addCell(cSignWrapper);

            float estimatedBottomHeight = Math.min(usableHeight, 232f);
            if (remainingSpace > estimatedBottomHeight) {
                tBottom.setTotalWidth(doc.right() - doc.left());
                tBottom.writeSelectedRows(0, -1, doc.left(), doc.bottom() + tBottom.getTotalHeight(), writer.getDirectContent());
            } else {
                doc.add(tBottom);
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF de Telefonía Móvil", e);
        }
    }

    private void escribirPaginaComputo(Document doc, PdfWriter writer, ResponsivaComputo r) throws DocumentException {
        PdfPTable header = new PdfPTable(new float[]{30f, 46f, 24f});
        header.setWidthPercentage(100);
        header.setSpacingAfter(8);

        header.addCell(createBrandHeaderCell(writer));

        Paragraph pCenter = new Paragraph();
        pCenter.setAlignment(Element.ALIGN_CENTER);
        pCenter.add(new Chunk("DIRECCION DE SISTEMAS\n", FONT_TITLE));
        pCenter.add(new Chunk("Por medio de la presente, el área de Sistemas hace entrega del siguiente equipo de cómputo:", FONT_TEXT));
        PdfPCell cCenter = new PdfPCell(pCenter);
        cCenter.setHorizontalAlignment(Element.ALIGN_CENTER);
        cCenter.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cCenter.setPadding(8);
        header.addCell(cCenter);

        String fechaStr = r.getFechaEntrega() != null ? r.getFechaEntrega().format(DATE_FMT) : "";
        PdfPCell cFecha = new PdfPCell(new Phrase("FECHA:\n\n" + fechaStr, FONT_BOLD));
        cFecha.setPadding(8);
        cFecha.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.addCell(cFecha);
        doc.add(header);

        PdfPTable tUser = new PdfPTable(new float[]{13f, 24f, 12f, 20f, 12f, 19f});
        tUser.setWidthPercentage(100);
        tUser.setSpacingAfter(8);
        addHeaderCell(tUser, "Datos del Usuario", 6);

        addLabelCell(tUser, "Nombre:");
        addValueCell(tUser, r.getNombreUsuario(), true);
        addLabelCell(tUser, "Ubicación:");
        addValueCell(tUser, r.getUbicacion(), false);
        addLabelCell(tUser, "No. Empleado:");
        addValueCell(tUser, r.getNumeroEmpleado(), false);

        addLabelCell(tUser, "Departamento:");
        addValueCell(tUser, r.getDepartamento(), false);
        addLabelCell(tUser, "Puesto:");
        addValueCell(tUser, r.getPuesto(), false);
        addLabelCell(tUser, "Correo:");
        addValueCell(tUser, r.getCorreo(), false);
        doc.add(tUser);

        PdfPTable tEq = new PdfPTable(new float[]{15f, 13f, 16f, 16f, 14f, 29f});
        tEq.setWidthPercentage(100);
        tEq.setSpacingAfter(8);
        addHeaderCell(tEq, "Características del Equipo", 6);
        addHeaderCell(tEq, "Equipo", 1);
        addHeaderCell(tEq, "Marca", 1);
        addHeaderCell(tEq, "Modelo", 1);
        addHeaderCell(tEq, "No. de serie", 1);
        addHeaderCell(tEq, "Hostname", 1);
        addHeaderCell(tEq, "Detalles", 1);

        if (r.getEquipos() != null) {
            for (EquipoItem item : r.getEquipos()) {
                addValueCell(tEq, item.getTipo(), true);
                addValueCell(tEq, item.getMarca(), false);
                addValueCell(tEq, item.getModelo(), false);
                addValueCell(tEq, item.getNumeroSerie(), false);
                addValueCell(tEq, item.getHostname(), false);
                addValueCell(tEq, item.getDetalles(), false);
            }
        }
        doc.add(tEq);

        PdfPTable tObs = new PdfPTable(1);
        tObs.setWidthPercentage(100);
        tObs.setSpacingAfter(6);
        addHeaderCell(tObs, "Observaciones:", 1);
        PdfPCell cObs = new PdfPCell(new Phrase(nvl(r.getObservaciones()), FONT_TEXT));
        cObs.setMinimumHeight(28);
        cObs.setPadding(5);
        tObs.addCell(cObs);
        doc.add(tObs);

        // Contenedor inferior anclado hasta el margen inferior de la hoja Carta
        float usableHeight = doc.getPageSize().getHeight() - doc.topMargin() - doc.bottomMargin();
        float currentY = writer.getVerticalPosition(true);
        float remainingSpace = Math.max(0f, currentY - doc.bottomMargin());

        PdfPTable tBottom = new PdfPTable(1);
        tBottom.setWidthPercentage(100);
        tBottom.setKeepTogether(true);

        PdfPCell cLegal = new PdfPCell(buildOriginalLegalParagraph());
        cLegal.setPadding(7);
        cLegal.setBorder(Rectangle.BOX);
        tBottom.addCell(cLegal);

        PdfPCell cSpacer = new PdfPCell(new Phrase(" "));
        cSpacer.setBorder(Rectangle.NO_BORDER);
        cSpacer.setFixedHeight(8f);
        tBottom.addCell(cSpacer);

        PdfPTable tSign = new PdfPTable(2);
        tSign.setWidthPercentage(100);
        addHeaderCellCenter(tSign, "Sistemas");
        addHeaderCellCenter(tSign, "Usuario");

        String sistemasName = nvl(r.getEntregaSistemas()).isBlank() ? "Sistemas" : r.getEntregaSistemas().trim();
        String usuarioName = nvl(r.getNombreUsuario()).trim();

        tSign.addCell(createSignatureCell(sistemasName));
        tSign.addCell(createSignatureCell(usuarioName));

        PdfPCell cSignWrapper = new PdfPCell(tSign);
        cSignWrapper.setBorder(Rectangle.NO_BORDER);
        cSignWrapper.setPadding(0);
        tBottom.addCell(cSignWrapper);

        float estimatedBottomHeight = Math.min(usableHeight, 240f);
        if (remainingSpace > estimatedBottomHeight) {
            tBottom.setTotalWidth(doc.right() - doc.left());
            tBottom.writeSelectedRows(0, -1, doc.left(), doc.bottom() + tBottom.getTotalHeight(), writer.getDirectContent());
        } else {
            doc.add(tBottom);
        }
    }

    private Paragraph buildOriginalLegalParagraph() {
        Paragraph pLegal = new Paragraph();
        pLegal.setLeading(9.8f);
        pLegal.add(new Chunk("1.- Este equipo es propiedad de El Nuevo Mundo México, S.A. el uso del mismo debe destinarse a tareas única y exclusivamente con fines de realizar los propósitos que el puesto que desempeñas requiere, cualquier uso indebido del mismo podría ser monitoreado y en su caso ser sancionado de acuerdo al Reglamento Interior, Código de Ética y la Normatividad vigente y en su caso ser sancionado de acuerdo a lo que dictaminen las instancias correspondientes.\n\n", FONT_LEGAL));
        pLegal.add(new Chunk("2.- Queda estrictamente prohibido la instalación de cualquier software para descarga de música, videos y contenido para adultos, así como juegos o animaciones y en caso contrario ser sancionado de acuerdo al Reglamento Interior, Código de Ética y la Normatividad vigente de acuerdo a lo que dictaminen las instancias correspondientes.\n\n", FONT_LEGAL));
        pLegal.add(new Chunk("3.- Se Prohíbe la instalación de Software ilegal o copias piratas en caso contrario se le retirara de inmediato el equipo y en su caso se realizara la denuncia correspondiente.\n\n", FONT_LEGAL));
        pLegal.add(new Chunk("4.- Cualquier daño derivado del abuso o mal uso del equipo será sancionado de acuerdo al monto de la reparación o substitución del mismo y a lo que regula el Reglamento Interior, Código de Ética y la Normatividad vigente.", FONT_LEGAL));
        return pLegal;
    }

    private PdfPCell createBrandHeaderCell(PdfWriter writer) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(5);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        try {
            PdfPTable inner = new PdfPTable(new float[]{42f, 58f});
            inner.setWidthPercentage(100);

            Image logoImg = createNuevoMundoLogoImage(writer);
            logoImg.scaleToFit(54f, 50f);
            PdfPCell cLogo = new PdfPCell(logoImg, false);
            cLogo.setBorder(Rectangle.NO_BORDER);
            cLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
            cLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cLogo.setPadding(1);
            inner.addCell(cLogo);

            PdfPCell cTxt = new PdfPCell(new Phrase("El Nuevo Mundo\nMéxico, S.A.", FONT_LABEL));
            cTxt.setBorder(Rectangle.NO_BORDER);
            cTxt.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cTxt.setPaddingLeft(4);
            inner.addCell(cTxt);

            cell.addElement(inner);
        } catch (Exception e) {
            cell.setPhrase(new Phrase("EL NUEVO MUNDO\nEl Nuevo Mundo México, S.A.", FONT_BRAND));
        }
        return cell;
    }

    private Image createNuevoMundoLogoImage(PdfWriter writer) throws Exception {
        float w = 140f;
        float h = 132f;
        PdfTemplate tpl = writer.getDirectContent().createTemplate(w, h);
        Color navy = new Color(12, 35, 75);

        float cx = 70f;
        float cy = 78f;
        float r = 34f;

        // Círculo exterior
        tpl.setColorStroke(navy);
        tpl.setLineWidth(5.5f);
        tpl.circle(cx, cy, r);
        tpl.stroke();

        // Vela con cruz
        tpl.setColorFill(navy);
        tpl.moveTo(58f, 101f);
        tpl.lineTo(82f, 101f);
        tpl.curveTo(79f, 91f, 79f, 91f, 82f, 81f);
        tpl.lineTo(72f, 81f);
        tpl.lineTo(72f, 77f);
        tpl.lineTo(68f, 77f);
        tpl.lineTo(68f, 81f);
        tpl.lineTo(58f, 81f);
        tpl.curveTo(61f, 91f, 61f, 91f, 58f, 101f);
        tpl.fill();

        tpl.setColorFill(Color.WHITE);
        tpl.rectangle(68.3f, 85f, 3.4f, 12f);
        tpl.rectangle(64f, 89.3f, 12f, 3.4f);
        tpl.fill();

        // Casco del barco
        tpl.setColorFill(navy);
        tpl.moveTo(47f, 79f);
        tpl.lineTo(56f, 79f);
        tpl.lineTo(60f, 74f);
        tpl.lineTo(89f, 74f);
        tpl.curveTo(87.5f, 64f, 80f, 57f, 69.5f, 57f);
        tpl.curveTo(59f, 57f, 52.5f, 64f, 51.5f, 74f);
        tpl.closePathFillStroke();

        tpl.setColorFill(Color.WHITE);
        tpl.moveTo(59f, 71f);
        tpl.lineTo(83.5f, 71f);
        tpl.curveTo(81.5f, 65.5f, 76.5f, 62f, 69.5f, 62f);
        tpl.curveTo(62.5f, 62f, 59.5f, 65.5f, 59f, 71f);
        tpl.fill();

        // Texto curvo EL NUEVO MUNDO
        BaseFont bf = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, false);
        String text = "EL NUEVO MUNDO";
        float textRadius = 47f;
        double startDeg = 198.0;
        double endDeg = 342.0;
        double step = (endDeg - startDeg) / (text.length() - 1);

        tpl.setColorFill(navy);
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == ' ') continue;
            double deg = startDeg + i * step;
            double rad = Math.toRadians(deg);
            float x = (float) (cx + textRadius * Math.cos(rad));
            float y = (float) (cy + textRadius * Math.sin(rad));
            float rotDeg = (float) (deg + 90.0);

            tpl.saveState();
            tpl.beginText();
            tpl.setFontAndSize(bf, 12.5f);
            tpl.setTextMatrix(
                    (float) Math.cos(Math.toRadians(rotDeg)),
                    (float) Math.sin(Math.toRadians(rotDeg)),
                    (float) -Math.sin(Math.toRadians(rotDeg)),
                    (float) Math.cos(Math.toRadians(rotDeg)),
                    x - 4f,
                    y
            );
            tpl.showText(String.valueOf(ch));
            tpl.endText();
            tpl.restoreState();
        }

        return Image.getInstance(tpl);
    }

    private PdfPCell createSignatureCell(String signerName) {
        PdfPCell cell = new PdfPCell();
        cell.setMinimumHeight(68f);
        cell.setPaddingTop(36f);
        cell.setPaddingLeft(12f);
        cell.setPaddingRight(12f);
        cell.setPaddingBottom(6f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_BOTTOM);

        PdfPTable lineTable = new PdfPTable(1);
        lineTable.setWidthPercentage(82f);
        lineTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell lineCell = new PdfPCell(new Phrase(" "));
        lineCell.setBorder(Rectangle.TOP);
        lineCell.setBorderWidthTop(0.8f);
        lineCell.setPaddingTop(3f);
        lineCell.setPaddingBottom(1f);
        lineCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        lineTable.addCell(lineCell);

        String displaySigner = nvl(signerName).trim();
        if (!displaySigner.isEmpty()) {
            PdfPCell nameCell = new PdfPCell(new Phrase(displaySigner, FONT_BOLD));
            nameCell.setBorder(Rectangle.NO_BORDER);
            nameCell.setPadding(0);
            nameCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            lineTable.addCell(nameCell);
        }

        PdfPCell subCell = new PdfPCell(new Phrase("Nombre y Firma", FONT_LEGAL));
        subCell.setBorder(Rectangle.NO_BORDER);
        subCell.setPaddingTop(1f);
        subCell.setPaddingBottom(0f);
        subCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        lineTable.addCell(subCell);

        cell.addElement(lineTable);
        return cell;
    }

    private void addHeaderCell(PdfPTable table, String text, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TH));
        cell.setColspan(colspan);
        cell.setBackgroundColor(NAVY);
        cell.setPadding(4);
        table.addCell(cell);
    }

    private void addHeaderCellCenter(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TH));
        cell.setBackgroundColor(NAVY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(4);
        table.addCell(cell);
    }

    private void addLabelCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_LABEL));
        cell.setBackgroundColor(SUB_BG);
        cell.setPadding(4);
        table.addCell(cell);
    }

    private void addValueCell(PdfPTable table, String text, boolean bold) {
        PdfPCell cell = new PdfPCell(new Phrase(nvl(text), bold ? FONT_BOLD : FONT_TEXT));
        cell.setPadding(4);
        table.addCell(cell);
    }

    private void addValueCenter(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(nvl(text), FONT_BOLD));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(4);
        table.addCell(cell);
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }
}