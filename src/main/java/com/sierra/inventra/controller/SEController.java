package com.sierra.inventra.controller;


import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.SellOrderDto;
import com.sierra.inventra.service.SEService;
import com.sierra.inventra.service.SellOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;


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
        if (purchaseOrderDto.getOrderDate() == null) {
            purchaseOrderDto.setOrderDate(LocalDate.now());
        }
        PurchaseOrderDto createdOrder = seService.addPurchaseOrder(purchaseOrderDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    @PutMapping("/UpdatePurchaseOrder/{poNumber}")
    public ResponseEntity<PurchaseOrderDto> updatePurchaseOrderByPoNumber(
            @PathVariable int poNumber,
            @RequestBody PurchaseOrderDto purchaseOrderDto) {
        if (purchaseOrderDto.getPoNumber() == null || poNumber != purchaseOrderDto.getPoNumber()) {
            throw new IllegalArgumentException("PO Number in path and body must match");
        }
        PurchaseOrderDto updatedOrder = seService.updatePurchaseOrderByPoNumber(poNumber, purchaseOrderDto);
        return ResponseEntity.ok(updatedOrder);
    }
    // Download PDF
    @GetMapping("/SalesExecutive/download/{poNumber}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Integer poNumber) {
        byte[] pdfData = seService.generatePdf(poNumber);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=order_"+poNumber+".pdf")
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
    public ResponseEntity<List<SellOrderDto>> getAllSellOrders() {
        List<SellOrderDto> orders = seService.getAllSellOrders();
        return ResponseEntity.ok(orders);
    }

    // Get filtered sell orders
    @GetMapping("/sell-orders/filter")
    public ResponseEntity<List<SellOrderDto>> getFilteredSellOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<SellOrderDto> orders = seService.getFilteredSellOrders(status, startDate, endDate);
        return ResponseEntity.ok(orders);
    }

    // Get single sell order
    @GetMapping("/sell-orders/{soNumber}")
    public ResponseEntity<SellOrderDto> getSellOrderBySoNumber(@PathVariable int soNumber) {
        SellOrderDto sellOrder = seService.getSellOrderBySoNumber(soNumber);
        return ResponseEntity.ok(sellOrder);
    }


    // Create new sell order
    @PostMapping("/SubmitSellOrder")
    public ResponseEntity<SellOrderDto> addSellOrder(@RequestBody SellOrderDto sellOrderDto) {
        if (sellOrderDto.getOrderDate() == null) {
            sellOrderDto.setOrderDate(LocalDate.now());
        }
        SellOrderDto createdOrder = seService.addSellOrder(sellOrderDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    // Update sell order
    @PutMapping("/sell-orders/{soNumber}")
    public ResponseEntity<SellOrderDto> updateSellOrder(
            @PathVariable int soNumber,
            @RequestBody SellOrderDto sellOrderDto) {

        // If soNumber in the body is null, set it from the path variable
        if (sellOrderDto.getSoNumber() == null) {
            sellOrderDto.setSoNumber(soNumber);
        }

        SellOrderDto updatedOrder = seService.updateSellOrderBySoNumber(soNumber, sellOrderDto);
        return ResponseEntity.ok(updatedOrder);
    }


    // Download sell order PDF
    @GetMapping("/download-sell/{soNumber}")
    public ResponseEntity<byte[]> downloadSellPdf(@PathVariable Integer soNumber) {
        byte[] pdfData = seService.generateSellPdf(soNumber);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sell_order_"+soNumber+".pdf")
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
}