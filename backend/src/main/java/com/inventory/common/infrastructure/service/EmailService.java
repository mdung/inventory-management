package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Service for sending emails, notifications, and alerts.
 * Supports both simple text emails and HTML emails with attachments.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.email.from-name:Inventory System}")
    private String fromName;

    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    /**
     * Send a simple text email.
     */
    @Async
    @Transactional
    public void sendSimpleEmail(String to, String subject, String text) {
        if (!emailEnabled) {
            log.info("Email sending is disabled. Would send to: {} with subject: {}", to, subject);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("Simple email sent successfully to: {} with subject: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send simple email to: {} with subject: {}. Error: {}", to, subject, e.getMessage(), e);
        }
    }

    /**
     * Send a simple text email to multiple recipients.
     */
    @Async
    @Transactional
    public void sendSimpleEmailToMultiple(List<String> to, String subject, String text) {
        if (!emailEnabled) {
            log.info("Email sending is disabled. Would send to {} recipients with subject: {}", to.size(), subject);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to.toArray(new String[0]));
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("Simple email sent successfully to {} recipients with subject: {}", to.size(), subject);
        } catch (Exception e) {
            log.error("Failed to send simple email to {} recipients with subject: {}. Error: {}", 
                    to.size(), subject, e.getMessage(), e);
        }
    }

    /**
     * Send an HTML email.
     */
    @Async
    @Transactional
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        if (!emailEnabled) {
            log.info("Email sending is disabled. Would send HTML email to: {} with subject: {}", to, subject);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("HTML email sent successfully to: {} with subject: {}", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send HTML email to: {} with subject: {}. Error: {}", to, subject, e.getMessage(), e);
        }
    }

    /**
     * Send an HTML email with attachments.
     */
    @Async
    @Transactional
    public void sendHtmlEmailWithAttachments(String to, String subject, String htmlContent, 
                                           Map<String, File> attachments) {
        if (!emailEnabled) {
            log.info("Email sending is disabled. Would send HTML email with attachments to: {} with subject: {}", 
                    to, subject);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            // Add attachments
            for (Map.Entry<String, File> attachment : attachments.entrySet()) {
                FileSystemResource file = new FileSystemResource(attachment.getValue());
                helper.addAttachment(attachment.getKey(), file);
            }

            mailSender.send(message);
            log.info("HTML email with {} attachments sent successfully to: {} with subject: {}", 
                    attachments.size(), to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send HTML email with attachments to: {} with subject: {}. Error: {}", 
                    to, subject, e.getMessage(), e);
        }
    }

    /**
     * Send a low stock alert email.
     */
    @Async
    @Transactional
    public void sendLowStockAlert(String to, String productName, String productSku, 
                                 String warehouseName, String locationName, 
                                 String currentQuantity, String reorderPoint) {
        String subject = "Low Stock Alert - " + productName;
        String htmlContent = buildLowStockAlertEmail(productName, productSku, warehouseName, 
                                                   locationName, currentQuantity, reorderPoint);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send a purchase order confirmation email.
     */
    @Async
    @Transactional
    public void sendPurchaseOrderConfirmation(String to, String poNumber, String supplierName, 
                                            String totalAmount, String expectedDelivery) {
        String subject = "Purchase Order Confirmation - " + poNumber;
        String htmlContent = buildPurchaseOrderConfirmationEmail(poNumber, supplierName, 
                                                               totalAmount, expectedDelivery);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send a sales order confirmation email.
     */
    @Async
    @Transactional
    public void sendSalesOrderConfirmation(String to, String soNumber, String customerName, 
                                         String totalAmount, String expectedShipment) {
        String subject = "Sales Order Confirmation - " + soNumber;
        String htmlContent = buildSalesOrderConfirmationEmail(soNumber, customerName, 
                                                             totalAmount, expectedShipment);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send a daily inventory summary email.
     */
    @Async
    @Transactional
    public void sendDailyInventorySummary(String to, Map<String, Object> summaryData) {
        String subject = "Daily Inventory Summary - " + summaryData.get("date");
        String htmlContent = buildDailyInventorySummaryEmail(summaryData);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send a system notification email.
     */
    @Async
    @Transactional
    public void sendSystemNotification(String to, String notificationType, String message, 
                                     Map<String, Object> additionalData) {
        String subject = "System Notification - " + notificationType;
        String htmlContent = buildSystemNotificationEmail(notificationType, message, additionalData);

        sendHtmlEmail(to, subject, htmlContent);
    }

    // Private helper methods for building email content

    private String buildLowStockAlertEmail(String productName, String productSku, 
                                         String warehouseName, String locationName, 
                                         String currentQuantity, String reorderPoint) {
        return """
                <html>
                <body>
                    <h2>Low Stock Alert</h2>
                    <p>The following product is running low on stock:</p>
                    <ul>
                        <li><strong>Product:</strong> %s</li>
                        <li><strong>SKU:</strong> %s</li>
                        <li><strong>Warehouse:</strong> %s</li>
                        <li><strong>Location:</strong> %s</li>
                        <li><strong>Current Quantity:</strong> %s</li>
                        <li><strong>Reorder Point:</strong> %s</li>
                    </ul>
                    <p>Please take action to replenish stock.</p>
                    <p>Best regards,<br>Inventory Management System</p>
                </body>
                </html>
                """.formatted(productName, productSku, warehouseName, locationName, 
                             currentQuantity, reorderPoint);
    }

    private String buildPurchaseOrderConfirmationEmail(String poNumber, String supplierName, 
                                                     String totalAmount, String expectedDelivery) {
        return """
                <html>
                <body>
                    <h2>Purchase Order Confirmation</h2>
                    <p>Your purchase order has been confirmed:</p>
                    <ul>
                        <li><strong>PO Number:</strong> %s</li>
                        <li><strong>Supplier:</strong> %s</li>
                        <li><strong>Total Amount:</strong> %s</li>
                        <li><strong>Expected Delivery:</strong> %s</li>
                    </ul>
                    <p>Thank you for your business.</p>
                    <p>Best regards,<br>Inventory Management System</p>
                </body>
                </html>
                """.formatted(poNumber, supplierName, totalAmount, expectedDelivery);
    }

    private String buildSalesOrderConfirmationEmail(String soNumber, String customerName, 
                                                   String totalAmount, String expectedShipment) {
        return """
                <html>
                <body>
                    <h2>Sales Order Confirmation</h2>
                    <p>Your sales order has been confirmed:</p>
                    <ul>
                        <li><strong>SO Number:</strong> %s</li>
                        <li><strong>Customer:</strong> %s</li>
                        <li><strong>Total Amount:</strong> %s</li>
                        <li><strong>Expected Shipment:</strong> %s</li>
                    </ul>
                    <p>Thank you for your order.</p>
                    <p>Best regards,<br>Inventory Management System</p>
                </body>
                </html>
                """.formatted(soNumber, customerName, totalAmount, expectedShipment);
    }

    private String buildDailyInventorySummaryEmail(Map<String, Object> summaryData) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        html.append("<h2>Daily Inventory Summary</h2>");
        html.append("<p><strong>Date:</strong> ").append(summaryData.get("date")).append("</p>");
        
        if (summaryData.containsKey("totalProducts")) {
            html.append("<p><strong>Total Products:</strong> ").append(summaryData.get("totalProducts")).append("</p>");
        }
        if (summaryData.containsKey("lowStockProducts")) {
            html.append("<p><strong>Low Stock Products:</strong> ").append(summaryData.get("lowStockProducts")).append("</p>");
        }
        if (summaryData.containsKey("totalValue")) {
            html.append("<p><strong>Total Inventory Value:</strong> ").append(summaryData.get("totalValue")).append("</p>");
        }
        
        html.append("<p>Best regards,<br>Inventory Management System</p>");
        html.append("</body></html>");
        
        return html.toString();
    }

    private String buildSystemNotificationEmail(String notificationType, String message, 
                                              Map<String, Object> additionalData) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        html.append("<h2>System Notification</h2>");
        html.append("<p><strong>Type:</strong> ").append(notificationType).append("</p>");
        html.append("<p><strong>Message:</strong> ").append(message).append("</p>");
        
        if (additionalData != null && !additionalData.isEmpty()) {
            html.append("<h3>Additional Information:</h3><ul>");
            for (Map.Entry<String, Object> entry : additionalData.entrySet()) {
                html.append("<li><strong>").append(entry.getKey()).append(":</strong> ")
                    .append(entry.getValue()).append("</li>");
            }
            html.append("</ul>");
        }
        
        html.append("<p>Best regards,<br>Inventory Management System</p>");
        html.append("</body></html>");
        
        return html.toString();
    }
}
