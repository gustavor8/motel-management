package management.motel.service.rental;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.RequiredArgsConstructor;
import management.motel.entity.ConsumptionItem;
import management.motel.entity.Rental;
import management.motel.enums.RentalTypeEnum;
import management.motel.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.awt.Color;

@Service
@RequiredArgsConstructor
public class RentalPdfService {

    private final ValidateRentalService validateRentalService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generateReceiptPdf(Long rentalId) {
        Rental rental = validateRentalService.getRentalById(rentalId);
        return generateReceiptPdf(rental);
    }

    public byte[] generateReceiptPdf(Rental rental) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(41, 128, 185));
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font discountFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(192, 57, 43));
            Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(39, 174, 96));

            // Title
            Paragraph title = new Paragraph("EXTRATO DE LOCAÇÃO E CONSUMO", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Motel Management System", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(15);
            document.add(subtitle);

            // Rental Metadata Table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(15);

            addCell(infoTable, "Código da Locação:", boldFont);
            addCell(infoTable, "#" + rental.getId(), normalFont);

            addCell(infoTable, "Suíte:", boldFont);
            addCell(infoTable, "Nº " + rental.getSuite().getNumber() + " (" + rental.getSuite().getType().getDescription() + ")", normalFont);

            addCell(infoTable, "Modalidade:", boldFont);
            addCell(infoTable, rental.getRentalType() == RentalTypeEnum.OVERNIGHT ? "PERNOITE" : "HORAS", normalFont);

            addCell(infoTable, "Data/Hora Entrada:", boldFont);
            addCell(infoTable, rental.getStartTime().format(DATE_FORMATTER), normalFont);

            addCell(infoTable, "Data/Hora Encerramento:", boldFont);
            addCell(infoTable, rental.getEndTime() != null ? rental.getEndTime().format(DATE_FORMATTER) : "Em andamento", normalFont);

            addCell(infoTable, "Atendido por:", boldFont);
            addCell(infoTable, rental.getRentedBy() != null ? rental.getRentedBy().getName() : "-", normalFont);

            addCell(infoTable, "Encerrado por:", boldFont);
            addCell(infoTable, rental.getClosedBy() != null ? rental.getClosedBy().getName() : "-", normalFont);

            document.add(infoTable);

            // Consumption Items Section Header
            Paragraph itemsHeader = new Paragraph("CONSUMO DE PRODUTOS", sectionFont);
            itemsHeader.setSpacingAfter(8);
            document.add(itemsHeader);

            // Consumption Items Table
            PdfPTable itemsTable = new PdfPTable(new float[]{4, 1, 2, 2});
            itemsTable.setWidthPercentage(100);
            itemsTable.setSpacingAfter(15);

            // Headers
            addHeaderCell(itemsTable, "Produto", boldFont);
            addHeaderCell(itemsTable, "Qtd", boldFont);
            addHeaderCell(itemsTable, "Preço Unitário", boldFont);
            addHeaderCell(itemsTable, "Total", boldFont);

            BigDecimal consumptionTotal = BigDecimal.ZERO;
            if (rental.getConsumption() != null && rental.getConsumption().getItems() != null && !rental.getConsumption().getItems().isEmpty()) {
                for (ConsumptionItem item : rental.getConsumption().getItems()) {
                    BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    consumptionTotal = consumptionTotal.add(itemTotal);

                    addItemCell(itemsTable, item.getProduct().getName(), normalFont, Element.ALIGN_LEFT);
                    addItemCell(itemsTable, String.valueOf(item.getQuantity()), normalFont, Element.ALIGN_CENTER);
                    addItemCell(itemsTable, "R$ " + formatMoney(item.getUnitPrice()), normalFont, Element.ALIGN_RIGHT);
                    addItemCell(itemsTable, "R$ " + formatMoney(itemTotal), normalFont, Element.ALIGN_RIGHT);
                }
            } else {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Nenhum item consumido", subtitleFont));
                emptyCell.setColspan(4);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell.setPadding(8);
                itemsTable.addCell(emptyCell);
            }

            document.add(itemsTable);

            // Financial Summary
            Paragraph summaryHeader = new Paragraph("RESUMO FINANCEIRO", sectionFont);
            summaryHeader.setSpacingAfter(8);
            document.add(summaryHeader);

            BigDecimal roomStayCost = calculateRoomStayCost(rental);
            BigDecimal discount = rental.getDiscountAmount() != null ? rental.getDiscountAmount() : BigDecimal.ZERO;
            BigDecimal subtotal = roomStayCost.add(consumptionTotal);
            BigDecimal finalTotal = rental.getTotalValue() != null ? rental.getTotalValue() : subtotal.subtract(discount);

            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(20);

            addSummaryRow(summaryTable, "Valor da Permanência (Suíte):", "R$ " + formatMoney(roomStayCost), normalFont);
            addSummaryRow(summaryTable, "Total em Consumo (Frigobar/Bar):", "R$ " + formatMoney(consumptionTotal), normalFont);
            addSummaryRow(summaryTable, "Subtotal:", "R$ " + formatMoney(subtotal), boldFont);

            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                addSummaryRow(summaryTable, "DESCONTO CONCEDIDO (-):", "R$ " + formatMoney(discount), discountFont);
            }

            addSummaryRow(summaryTable, "VALOR TOTAL DA CONTA:", "R$ " + formatMoney(finalTotal), totalFont);

            document.add(summaryTable);

            // Footer
            Paragraph footer = new Paragraph("Obrigado pela preferência! Volte sempre.", subtitleFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Error generating receipt PDF: " + e.getMessage());
        }
    }

    private BigDecimal calculateRoomStayCost(Rental rental) {
        if (rental.getEndTime() == null) {
            return rental.getBaseRateAtStart();
        }

        RentalTypeEnum type = rental.getRentalType() != null ? rental.getRentalType() : RentalTypeEnum.HOURLY;
        BigDecimal baseRate = rental.getBaseRateAtStart();

        Duration duration = Duration.between(rental.getStartTime(), rental.getEndTime());
        long totalMinutes = Math.max(0, duration.toMinutes());

        if (type == RentalTypeEnum.HOURLY) {
            if (totalMinutes <= 70L) {
                return baseRate;
            }
            long extraMinutes = totalMinutes - 70L;
            long extraHours = (extraMinutes + 59) / 60;
            return baseRate.multiply(BigDecimal.valueOf(1 + extraHours));
        } else {
            if (totalMinutes <= 730L) {
                return baseRate;
            }
            long extraMinutes = totalMinutes - 730L;
            long extraHours = (extraMinutes + 59) / 60;
            BigDecimal hourlyExtraRate = baseRate.divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
            return baseRate.add(hourlyExtraRate.multiply(BigDecimal.valueOf(extraHours)));
        }
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        table.addCell(cell);
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(236, 240, 241));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addItemCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setPadding(5);
        labelCell.setBorder(Rectangle.BOTTOM);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, font));
        valueCell.setPadding(5);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setBorder(Rectangle.BOTTOM);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private String formatMoney(BigDecimal amount) {
        return amount != null ? amount.setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
    }
}
