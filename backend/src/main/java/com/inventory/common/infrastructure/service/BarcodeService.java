package com.inventory.common.infrastructure.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.oned.Code39Writer;
import com.google.zxing.oned.EAN13Writer;
import com.google.zxing.oned.EAN8Writer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for generating various types of barcodes and QR codes.
 * Supports multiple barcode formats and QR codes for inventory management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BarcodeService {

    @Value("${app.barcode.default-width:300}")
    private int defaultWidth;

    @Value("${app.barcode.default-height:100}")
    private int defaultHeight;

    @Value("${app.barcode.qr-default-size:300}")
    private int qrDefaultSize;

    @Value("${app.barcode.image-format:PNG}")
    private String imageFormat;

    /**
     * Generate a QR code as a byte array.
     */
    public byte[] generateQRCode(String content) throws WriterException, IOException {
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code with custom dimensions.
     */
    public byte[] generateQRCode(String content, int width, int height) throws WriterException, IOException {
        log.debug("Generating QR code for content: {} with dimensions: {}x{}", content, width, height);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return convertImageToBytes(image);
    }

    /**
     * Generate a Code 128 barcode.
     */
    public byte[] generateCode128(String content) throws WriterException, IOException {
        return generateCode128(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate a Code 128 barcode with custom dimensions.
     */
    public byte[] generateCode128(String content, int width, int height) throws WriterException, IOException {
        log.debug("Generating Code 128 barcode for content: {} with dimensions: {}x{}", content, width, height);

        Code128Writer code128Writer = new Code128Writer();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix bitMatrix = code128Writer.encode(content, BarcodeFormat.CODE_128, width, height, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return convertImageToBytes(image);
    }

    /**
     * Generate a Code 39 barcode.
     */
    public byte[] generateCode39(String content) throws WriterException, IOException {
        return generateCode39(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate a Code 39 barcode with custom dimensions.
     */
    public byte[] generateCode39(String content, int width, int height) throws WriterException, IOException {
        log.debug("Generating Code 39 barcode for content: {} with dimensions: {}x{}", content, width, height);

        Code39Writer code39Writer = new Code39Writer();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix bitMatrix = code39Writer.encode(content, BarcodeFormat.CODE_39, width, height, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return convertImageToBytes(image);
    }

    /**
     * Generate an EAN-13 barcode.
     */
    public byte[] generateEAN13(String content) throws WriterException, IOException {
        return generateEAN13(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate an EAN-13 barcode with custom dimensions.
     */
    public byte[] generateEAN13(String content, int width, int height) throws WriterException, IOException {
        log.debug("Generating EAN-13 barcode for content: {} with dimensions: {}x{}", content, width, height);

        if (content.length() != 13) {
            throw new IllegalArgumentException("EAN-13 barcode must be exactly 13 digits");
        }

        EAN13Writer ean13Writer = new EAN13Writer();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix bitMatrix = ean13Writer.encode(content, BarcodeFormat.EAN_13, width, height, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return convertImageToBytes(image);
    }

    /**
     * Generate an EAN-8 barcode.
     */
    public byte[] generateEAN8(String content) throws WriterException, IOException {
        return generateEAN8(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate an EAN-8 barcode with custom dimensions.
     */
    public byte[] generateEAN8(String content, int width, int height) throws WriterException, IOException {
        log.debug("Generating EAN-8 barcode for content: {} with dimensions: {}x{}", content, width, height);

        if (content.length() != 8) {
            throw new IllegalArgumentException("EAN-8 barcode must be exactly 8 digits");
        }

        EAN8Writer ean8Writer = new EAN8Writer();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix bitMatrix = ean8Writer.encode(content, BarcodeFormat.EAN_8, width, height, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        return convertImageToBytes(image);
    }

    /**
     * Generate a product barcode (Code 128) with product information.
     */
    public byte[] generateProductBarcode(String sku, String productName) throws WriterException, IOException {
        String content = String.format("SKU:%s|NAME:%s", sku, productName);
        return generateCode128(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate a location barcode (Code 39) for warehouse locations.
     */
    public byte[] generateLocationBarcode(String warehouseCode, String locationCode) throws WriterException, IOException {
        String content = String.format("WH:%s|LOC:%s", warehouseCode, locationCode);
        return generateCode39(content, defaultWidth, defaultHeight);
    }

    /**
     * Generate a QR code for a product with detailed information.
     */
    public byte[] generateProductQRCode(String sku, String productName, String category, String price) throws WriterException, IOException {
        String content = String.format("""
                Product Information:
                SKU: %s
                Name: %s
                Category: %s
                Price: %s
                """, sku, productName, category, price);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code for a stock item with inventory information.
     */
    public byte[] generateStockItemQRCode(String sku, String location, String quantity, String lastUpdated) throws WriterException, IOException {
        String content = String.format("""
                Stock Information:
                SKU: %s
                Location: %s
                Quantity: %s
                Last Updated: %s
                """, sku, location, quantity, lastUpdated);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code for a purchase order.
     */
    public byte[] generatePurchaseOrderQRCode(String poNumber, String supplier, String totalAmount, String status) throws WriterException, IOException {
        String content = String.format("""
                Purchase Order:
                PO Number: %s
                Supplier: %s
                Total Amount: %s
                Status: %s
                """, poNumber, supplier, totalAmount, status);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code for a sales order.
     */
    public byte[] generateSalesOrderQRCode(String soNumber, String customer, String totalAmount, String status) throws WriterException, IOException {
        String content = String.format("""
                Sales Order:
                SO Number: %s
                Customer: %s
                Total Amount: %s
                Status: %s
                """, soNumber, customer, totalAmount, status);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code for a shipment.
     */
    public byte[] generateShipmentQRCode(String trackingNumber, String carrier, String destination, String estimatedDelivery) throws WriterException, IOException {
        String content = String.format("""
                Shipment Information:
                Tracking Number: %s
                Carrier: %s
                Destination: %s
                Estimated Delivery: %s
                """, trackingNumber, carrier, destination, estimatedDelivery);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Generate a QR code for a cycle count session.
     */
    public byte[] generateCycleCountQRCode(String sessionId, String warehouse, String location, String date) throws WriterException, IOException {
        String content = String.format("""
                Cycle Count Session:
                Session ID: %s
                Warehouse: %s
                Location: %s
                Date: %s
                """, sessionId, warehouse, location, date);
        return generateQRCode(content, qrDefaultSize, qrDefaultSize);
    }

    /**
     * Convert BufferedImage to byte array.
     */
    private byte[] convertImageToBytes(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, imageFormat, baos);
        return baos.toByteArray();
    }

    /**
     * Get supported barcode formats.
     */
    public Map<String, String> getSupportedFormats() {
        Map<String, String> formats = new HashMap<>();
        formats.put("QR_CODE", "QR Code - 2D matrix code for complex data");
        formats.put("CODE_128", "Code 128 - Alphanumeric barcode");
        formats.put("CODE_39", "Code 39 - Alphanumeric barcode");
        formats.put("EAN_13", "EAN-13 - 13-digit product barcode");
        formats.put("EAN_8", "EAN-8 - 8-digit product barcode");
        return formats;
    }

    /**
     * Get default dimensions for different barcode types.
     */
    public Map<String, Map<String, Integer>> getDefaultDimensions() {
        Map<String, Map<String, Integer>> dimensions = new HashMap<>();
        
        Map<String, Integer> standard = new HashMap<>();
        standard.put("width", defaultWidth);
        standard.put("height", defaultHeight);
        dimensions.put("standard", standard);
        
        Map<String, Integer> qr = new HashMap<>();
        qr.put("width", qrDefaultSize);
        qr.put("height", qrDefaultSize);
        dimensions.put("qr", qr);
        
        return dimensions;
    }
}
