package com.sierra.inventra.controller;

import com.sierra.inventra.model.PurchaseOrders; // adjust to your actual package name

import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.model.Supplier;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.service.SEService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")
public class SEController {
    @Autowired
    private SEService seService;

    // Get all orders
    @GetMapping("/SalesExecutive/orders")
    public ResponseEntity<List<PurchaseOrderDto>> getAllOrders() {
        List<PurchaseOrderDto> orders = seService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/SalesExecutive/orders/filter")
    public ResponseEntity<List<PurchaseOrderDto>> getFilteredOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<PurchaseOrderDto> orders = seService.getFilteredOrders(status, startDate, endDate);
        return ResponseEntity.ok(orders);
    }

    // Get single order
    @GetMapping("/SalesExecutive/orders/{poNumber}")
    public ResponseEntity<PurchaseOrderDto> getOrderById(@PathVariable Integer poNumber) {
        PurchaseOrderDto order = seService.getOrderById(poNumber);
        return ResponseEntity.ok(order);
    }

    // Create new order - Modified to ensure orderDate is set
    @PostMapping("/SalesExecutive/SubmitPurchaseOrder")
    public ResponseEntity<PurchaseOrderDto> addPurchaseOrder(@RequestBody PurchaseOrderDto purchaseOrderDto) {
        // Ensure orderDate is set to current date if not provided
        if (purchaseOrderDto.getDate() == null) {
            purchaseOrderDto.setDate(LocalDate.now());
        }
        PurchaseOrderDto createdOrder = seService.addPurchaseOrder(purchaseOrderDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    @PutMapping("/UpdatePurchaseOrder/{poNumber}")
    public ResponseEntity<PurchaseOrderDto> updatePurchaseOrderByPoNumber(
            @PathVariable int poNumber,
            @RequestBody PurchaseOrderDto purchaseOrderDto) {

        // First handle the null case separately
        Integer dtoPoNumber = purchaseOrderDto.getPoNumber();
        if (dtoPoNumber == null) {
            throw new IllegalArgumentException("PO Number in request body cannot be null");
        }

        // Now safe to compare
        if (poNumber != dtoPoNumber) {
            throw new IllegalArgumentException(
                    String.format("PO Number mismatch. Path: %d, Body: %d", poNumber, dtoPoNumber));
        }

        return ResponseEntity.ok(
                seService.updatePurchaseOrderByPoNumber(poNumber, purchaseOrderDto));
    }

    // Download PDF
    @GetMapping("/SalesExecutive/download/{poNumber}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Integer poNumber) {
        byte[] pdfData = seService.generatePdf(poNumber);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=order_" + poNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfData);
    }

    // Delete order
    @DeleteMapping("/SalesExecutive/delete/{poNumber}")
    public ResponseEntity<String> deletePendingOrder(@PathVariable Integer poNumber) {
        boolean isDeleted = seService.deletePendingOrder(poNumber);
        if (isDeleted) {
            return ResponseEntity.ok("Pending order deleted successfully.");
        } else {
            return ResponseEntity.status(404).body("Order not found or not in pending status.");
        }
    }

    // Get all sell orders
    @GetMapping("/sell-orders")
    public ResponseEntity<List<SellOrdersDto>> getAllSellOrders() {
        List<SellOrdersDto> orders = seService.getAllSellOrders();
        return ResponseEntity.ok(orders);
    }

    // Get filtered sell orders
    @GetMapping("/sell-orders/filter")
    public ResponseEntity<List<SellOrdersDto>> getFilteredSellOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<SellOrdersDto> orders = seService.getFilteredSellOrders(status, startDate, endDate);
        return ResponseEntity.ok(orders);
    }

    // Get single sell order
    @GetMapping("/sell-orders/{soNumber}")
    public ResponseEntity<SellOrdersDto> getSellOrderBySoNumber(@PathVariable int soNumber) {
        SellOrdersDto sellOrder = seService.getSellOrderBySoNumber(soNumber);
        return ResponseEntity.ok(sellOrder);
    }

    // Create new sell order
    @PostMapping("/SubmitSellOrder")
    public ResponseEntity<SellOrdersDto> addSellOrder(@RequestBody SellOrdersDto sellOrdersDto) {
        if (sellOrdersDto.getOrderDate() == null) {
            sellOrdersDto.setOrderDate(LocalDate.now());
        }
        SellOrdersDto createdOrder = seService.addSellOrder(sellOrdersDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    // Update sell order
    @PutMapping("/sell-orders/{soNumber}")
    public ResponseEntity<SellOrdersDto> updateSellOrder(
            @PathVariable int soNumber,
            @RequestBody SellOrdersDto sellOrdersDto) {

        // If soNumber in the body is null, set it from the path variable
        if (sellOrdersDto.getSoNumber() == null) {
            sellOrdersDto.setSoNumber(soNumber);
        }

        SellOrdersDto updatedOrder = seService.updateSellOrderBySoNumber(soNumber, sellOrdersDto);
        return ResponseEntity.ok(updatedOrder);
    }

    // Download sell order PDF
    @GetMapping("/download-sell/{soNumber}")
    public ResponseEntity<byte[]> downloadSellPdf(@PathVariable Integer soNumber) {
        byte[] pdfData = seService.generateSellPdf(soNumber);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sell_order_" + soNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfData);
    }

    // Delete sell order
    @DeleteMapping("/delete-sell/{soNumber}")
    public ResponseEntity<String> deletePendingSellOrder(@PathVariable Integer soNumber) {
        boolean isDeleted = seService.deletePendingSellOrder(soNumber);
        if (isDeleted) {
            return ResponseEntity.ok("Pending sell order deleted successfully.");
        } else {
            return ResponseEntity.status(404).body("Sell order not found or not in pending status.");
        }
    }

    @RestController
    @RequestMapping("/api/purchase-orders")
    public class PurchaseOrderController {

        @Autowired
        private PurchaseOrderRepo purchaseOrderRepo;

//        @Autowired
//        private SEService.EmailService emailService;

//        @PostMapping("/{poNumber}/send-email")
//        public ResponseEntity<?> sendInvoiceToSupplier(@PathVariable Integer poNumber) {
//            try {
//                // 1. First get Optional<PurchaseOrders>, then call orElseThrow
//                PurchaseOrders order = purchaseOrderRepo.findById(poNumber)
//                        .orElseThrow(() -> new ResponseStatusException(
//                                HttpStatus.NOT_FOUND,
//                                "Purchase order not found with number: " + poNumber));
//
//                // 2. Proper null-safe supplier email access
//                String supplierEmail = Optional.ofNullable(order.getSupplier())
//                        .map(Supplier::getSupEmail)
//                        .filter(email -> !email.isBlank())
//                        .orElseThrow(() -> new ResponseStatusException(
//                                HttpStatus.BAD_REQUEST,
//                                "Supplier email not available for this order"));
//
//                // 3. Send email
//                String emailBody = generateInvoiceText(order);
//                emailService.sendEmail(supplierEmail, "Invoice for PO #" + poNumber, emailBody);
//
//                return ResponseEntity.ok(Map.of(
//                        "success", true,
//                        "message", "Email sent successfully",
//                        "poNumber", poNumber));
//
//            } catch (ResponseStatusException ex) {
//                return ResponseEntity.status(ex.getStatusCode())
//                        .body(Map.of(
//                                "success", false,
//                                "message", ex.getReason(),
//                                "poNumber", poNumber));
//            } catch (Exception ex) {
//                return ResponseEntity.internalServerError()
//                        .body(Map.of(
//                                "success", false,
//                                "message", "Failed to send email: " + ex.getMessage(),
//                                "poNumber", poNumber));
//            }
//        }

        private String generateInvoiceText(PurchaseOrders order) {
            return String.format(
                    "Invoice #%d\nDate: %s\nSupplier: %s\nItem: %s\nQuantity: %d\nTotal: %.2f",
                    order.getPoNumber(),
                    order.getDate(),
                    order.getSupplier().getSupName(),
                    order.getItemCode().getItemName(),
                    order.getQuantity(),
                    order.getTotalAmount());
        }
    }

    // New endpoint to get sell item options
    @GetMapping("/sell-items/options")
    public ResponseEntity<List<String>> getSellItemOptions() {
        List<String> options = seService.getSellItemOptions();
        return ResponseEntity.ok(options);
    }
}