package com.sierra.inventra.service;

import com.sierra.inventra.dto.OrderDto;
import com.sierra.inventra.model.Orders;
import com.sierra.inventra.repo.OrderRepo;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class SEService {

    @Autowired
    private OrderRepo orderRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Method to get all available item options for dropdown
    public List<String> getItemOptions() {
        return Arrays.asList(
                "A001 - AA",
                "A002 - AB",
                "A003 - AC",
                "A004 - AD",
                "B001 - BA",
                "B002 - BB",
                "B003 - BC",
                "B004 - BD"
        );
    }

    // Method to Add a New Purchase Order (updated to handle item code-name)
    public OrderDto addPurchaseOrder(OrderDto orderDto) {
        // The itemCode and itemName are already split in the frontend
        Orders order = modelMapper.map(orderDto, Orders.class);
        order.setStatus("PENDING"); // Ensure status is set
        Orders savedOrder = orderRepository.save(order);
        return modelMapper.map(savedOrder, OrderDto.class);
    }

    // Rest of the methods remain exactly the same
    public boolean deletePendingOrder(Integer poNumber) {
        Optional<Orders> orderOptional = orderRepository.findById(poNumber);
        if (orderOptional.isPresent()) {
            Orders order = orderOptional.get();
            if ("pending".equalsIgnoreCase(order.getStatus())) {
                orderRepository.deleteById(poNumber);
                return true;
            }
        }
        return false;
    }

    public byte[] generatePdf(Integer poNumber) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Product Inventory Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            List<Orders> products = orderRepository.findAll();

            PdfPTable table = new PdfPTable(9);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            table.setWidths(new float[]{1f, 3f, 3f, 1f, 1f, 2f, 1f, 1f, 1f});

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            String[] headers = {"PO Number", "Supplier Name", "Supplier Address", "Supplier VAT Number",
                    "Item Code", "Item Name", "Quantity", "Rate(LKR)", "Total Amount(LKR)"};

            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                table.addCell(cell);
            }

            for (Orders product : products) {
                table.addCell(String.valueOf(product.getPoNumber()));
                table.addCell(product.getSupName());
                table.addCell(product.getSupAddress());
                table.addCell(String.valueOf(product.getSupVAT()));
                table.addCell(String.valueOf(product.getItemCode()));
                table.addCell(product.getItemName());
                table.addCell(String.valueOf(product.getQuantity()));
                table.addCell(String.valueOf(product.getRate()));
                table.addCell(String.valueOf(product.getTotalAmount()));
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }


    public OrderDto getOrderById(Integer poNumber) {
        Orders order = orderRepository.findById(poNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with PO Number: " + poNumber));

        OrderDto orderDto = modelMapper.map(order, OrderDto.class);

        // Combine item code and name for the dropdown selection
        orderDto.setItemSelection(order.getItemCode() + " - " + order.getItemName());

        return orderDto;
    }

    public List<OrderDto> getAllOrders() {
        List<Orders> orders = orderRepository.findAll();
        return orders.stream()
                .map(order -> {
                    OrderDto dto = modelMapper.map(order, OrderDto.class);
                    // Format item for display
                    dto.setItemDisplay(order.getItemCode() + " - " + order.getItemName());
                    return dto;
                })
                .collect(Collectors.toList());
    }


    public List<OrderDto> getFilteredOrders(String status, LocalDate startDate, LocalDate endDate) {
        // Create base query specification
        Specification<Orders> spec = Specification.where(null);

        // Add status filter if provided
        if (status != null && !status.trim().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("status")), status.toLowerCase()));
        }

        // Add date range filters if provided
        if (startDate != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("orderDate"),
                            startDate.atStartOfDay()));
        }

        if (endDate != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("orderDate"),
                            endDate.atTime(23, 59, 59)));
        }

        // Execute query and convert results to DTOs
        List<Orders> filteredOrders = orderRepository.findAll((Sort) spec);

        return filteredOrders.stream()
                .map(order -> {
                    OrderDto dto = modelMapper.map(order, OrderDto.class);
                    // Format item for display
                    dto.setItemDisplay(order.getItemCode() + " - " + order.getItemName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public OrderDto updateOrder(Integer poNumber, OrderDto orderDto) {
        Orders existingOrder = orderRepository.findById(poNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Update fields - add your business logic here
        existingOrder.setSupName(orderDto.getSupName());
        existingOrder.setSupAddress(orderDto.getSupAddress());
        // ... other fields ...

        Orders savedOrder = orderRepository.save(existingOrder);
        return modelMapper.map(savedOrder, OrderDto.class);
    }
}