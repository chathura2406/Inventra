package com.sierra.inventra.controller;


import com.sierra.inventra.dto.OrderDto;
import com.sierra.inventra.model.Orders;
import com.sierra.inventra.service.SEService;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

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
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        List<OrderDto> orders = seService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    @GetMapping("/SalesExecutive/orders/filter")
    public ResponseEntity<List<OrderDto>> getFilteredOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<OrderDto> orders = seService.getFilteredOrders(status, startDate, endDate);
        return ResponseEntity.ok(orders);
    }
    // Get single order
    @GetMapping("/SalesExecutive/orders/{poNumber}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Integer poNumber) {
        OrderDto order = seService.getOrderById(poNumber);
        return ResponseEntity.ok(order);
    }

    // Existing endpoints...
    @PostMapping("/SalesExecutive/SubmitPurchaseOrder")
    public ResponseEntity<OrderDto> addPurchaseOrder(@RequestBody OrderDto orderDto) {
        OrderDto createdOrder = seService.addPurchaseOrder(orderDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }


    @GetMapping("/SalesExecutive/download/{poNumber}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Integer poNumber) {
        byte[] pdfData = seService.generatePdf(poNumber);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=order_"+poNumber+".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfData);
    }

    @DeleteMapping("/SalesExecutive/delete/{poNumber}")
    public ResponseEntity<String> deletePendingOrder(@PathVariable Integer poNumber) {
        boolean isDeleted = seService.deletePendingOrder(poNumber);
        if (isDeleted) {
            return ResponseEntity.ok("Pending order deleted successfully.");
        } else {
            return ResponseEntity.status(404).body("Order not found or not in pending status.");
        }
    }

    @PutMapping("/SalesExecutive/orders/{poNumber}")
    public ResponseEntity<OrderDto> updateOrder(
            @PathVariable Integer poNumber,
            @RequestBody OrderDto orderDto) {
        try {
            OrderDto existingOrder = seService.getOrderById(poNumber);
            if (existingOrder == null) {
                return ResponseEntity.notFound().build();
            }

            if (!"pending".equalsIgnoreCase(existingOrder.getStatus())) {
                // Create an error response DTO
                OrderDto errorDto = new OrderDto();
                errorDto.setErrorMessage("Only pending orders can be modified");
                return ResponseEntity.badRequest().body(errorDto);
            }

            OrderDto updatedOrder = seService.updateOrder(poNumber, orderDto);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            OrderDto errorDto = new OrderDto();
            errorDto.setErrorMessage(e.getMessage());
            return ResponseEntity.internalServerError().body(errorDto);
        }
    }
}