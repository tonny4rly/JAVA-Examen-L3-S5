package res.project.reservation_place.service;

import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.io.image.ImageDataFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import res.project.reservation_place.model.Reservation;

import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

import org.springframework.core.io.ByteArrayResource;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Autowired
    private QRCodeService qrCodeService;

    @Value("${app.email.from}")
    private String fromEmail;

    public void sendReservationConfirmation(Reservation reservation) throws Exception {
        // Générer le QR Code en base64
       String qrContent = String.format(
            "========================================\n" +
            "          BILLET ÉVÉNEMENT\n" +
            "========================================\n" +
            "Référence : %s\n" +
            "Événement : %s\n" +
            "Date      : %s\n" +
            "Lieu      : %s\n" +
            "Places    : %d\n" +
            "Total     : %.2f €\n" +
            "========================================\n" +
            "Client    : %s %s\n" +
            "Email     : %s\n" +
            "========================================\n" +
            "Présentez ce billet à l'entrée\n" +
            "========================================",
            reservation.getBookingReference(),
            reservation.getEvent().getTitle(),
            reservation.getEvent().getStartDate(),
            reservation.getEvent().getLocation(),
            reservation.getNumberOfTickets(),
            reservation.getTotalPrice(),
            reservation.getUser().getFirstName(),
            reservation.getUser().getLastName(),
            reservation.getUser().getEmail()
        );
        
        String qrCodeBase64 = qrCodeService.generateQRCodeBase64(qrContent, 300, 300);
        
        // Générer le PDF
        byte[] pdfBytes = generateTicketPdf(reservation, qrCodeBase64);
        
        // Préparer l'email
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom("TikiPlace@gmail.com", "TikiPlace - Réservation d'événements");
        helper.setTo(reservation.getUser().getEmail());
        helper.setSubject("Confirmation de réservation - " + reservation.getBookingReference());
        
        // Template HTML pour l'email
        Context context = new Context();
        context.setVariable("reservation", reservation);
        context.setVariable("qrCodeBase64", qrCodeBase64);
        String htmlContent = templateEngine.process("email-ticket", context);
        helper.setText(htmlContent, true);
        
        // Attacher le PDF
        helper.addAttachment("billet_" + reservation.getBookingReference() + ".pdf", 
                            new ByteArrayResource(pdfBytes), "application/pdf");
        
        mailSender.send(message);
    }

    private byte[] generateTicketPdf(Reservation reservation, String qrCodeBase64) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc, PageSize.A4);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        // Titre
        document.add(new Paragraph("BILLET ÉVÉNEMENT")
            .setTextAlignment(TextAlignment.CENTER)
            .setFontSize(24)
            .setBold());
        
        document.add(new Paragraph(" ")
            .setFontSize(20));
        
        // Infos événement
        document.add(new Paragraph("Événement: " + reservation.getEvent().getTitle())
            .setFontSize(14));
        document.add(new Paragraph("Date: " + reservation.getEvent().getStartDate().format(formatter))
            .setFontSize(14));
        document.add(new Paragraph("Lieu: " + reservation.getEvent().getLocation())
            .setFontSize(14));
        document.add(new Paragraph("Places: " + reservation.getNumberOfTickets())
            .setFontSize(14));
        document.add(new Paragraph("Total: " + reservation.getTotalPrice() + " €")
            .setFontSize(14));
        document.add(new Paragraph("Référence: " + reservation.getBookingReference())
            .setFontSize(14));
        
        document.add(new Paragraph(" ")
            .setFontSize(20));
        
        // QR Code (agrandi)
        byte[] qrBytes = Base64.getDecoder().decode(qrCodeBase64);
        Image qrImage = new Image(ImageDataFactory.create(qrBytes));
        qrImage.setWidth(200);
        qrImage.setHeight(200);
        qrImage.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.CENTER);
        document.add(qrImage);
        
        document.add(new Paragraph("Scannez ce QR code à l'entrée")
            .setTextAlignment(TextAlignment.CENTER)
            .setFontSize(12));
        
        document.close();
        return baos.toByteArray();
    }
}