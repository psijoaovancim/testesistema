package com.algaworks.sistema_vendas.service.report;

import com.algaworks.sistema_vendas.model.Pedido;
import com.algaworks.sistema_vendas.model.ItemPedido;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class RelatorioPedidoService {

    public ByteArrayInputStream gerarPDF(Pedido pedido) throws DocumentException {
        Document doc = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, out);

        doc.open();
        com.itextpdf.text.Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLUE);
        com.itextpdf.text.Font texto = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);

        doc.add(new Paragraph("Relatório de Pedido #" + pedido.getId(), titulo));
        doc.add(new Paragraph("Cliente: " + pedido.getCliente().getNome(), texto));
        doc.add(new Paragraph("Data: " + pedido.getDataPedido(), texto));
        doc.add(Chunk.NEWLINE);

        PdfPTable tabela = new PdfPTable(4);
        tabela.setWidthPercentage(100);
        tabela.addCell("Produto");
        tabela.addCell("Qtd");
        tabela.addCell("Preço");
        tabela.addCell("Subtotal");

        for (ItemPedido item : pedido.getItens()) {
            tabela.addCell(item.getProduto().getNome());
            tabela.addCell(item.getQuantidade().toString());
            tabela.addCell("R$ " + item.getProduto().getPreco());
            tabela.addCell("R$ " + item.getSubtotal());
        }

        PdfPCell totalCell = new PdfPCell(new Phrase("TOTAL: R$ " + pedido.getValorTotal(), titulo));
        totalCell.setColspan(4);
        totalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabela.addCell(totalCell);

        doc.add(tabela);
        doc.close();

        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream gerarExcel(Pedido pedido) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Pedido " + pedido.getId());

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Produto");
            header.createCell(1).setCellValue("Qtd");
            header.createCell(2).setCellValue("Preço");
            header.createCell(3).setCellValue("Subtotal");

            int linha = 1;
            for (ItemPedido item : pedido.getItens()) {
                Row row = sheet.createRow(linha++);
                row.createCell(0).setCellValue(item.getProduto().getNome());
                row.createCell(1).setCellValue(item.getQuantidade());
                row.createCell(2).setCellValue(item.getProduto().getPreco().doubleValue());
                row.createCell(3).setCellValue(item.getSubtotal().doubleValue());
            }

            Row totalRow = sheet.createRow(linha);
            totalRow.createCell(2).setCellValue("TOTAL:");
            totalRow.createCell(3).setCellValue(pedido.getValorTotal().doubleValue());

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}
