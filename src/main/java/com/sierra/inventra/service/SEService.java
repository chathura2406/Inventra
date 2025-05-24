package com.sierra.inventra.service;

import com.sierra.inventra.dto.CustomerDto;
import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.SellOrderDto;
import com.sierra.inventra.dto.SupplierDto;
import com.example.crud.model.*;
import com.example.crud.repo.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.sierra.inventra.model.*;
import com.sierra.inventra.repo.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@Transactional
public class SEService {

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepository;

    @Autowired
    private SupplierRepo supplierRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private StockRepo stocksRepository;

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
                "B004 - BD");
    }

    public PurchaseOrderDto addPurchaseOrder(PurchaseOrderDto purchaseOrderDto) {
        // Validate input
        if (purchaseOrderDto.getSupplier() == null) {
            throw new IllegalArgumentException("Supplier information is required");
        }

        SupplierDto supplierDto = purchaseOrderDto.getSupplier();
        if (supplierDto.getSupVAT() == null) {
            throw new IllegalArgumentException("Supplier VAT/NIC number is required");
        }

        // Handle supplier - create new or update existing
        Supplier supplier;
        Optional<Supplier> existingSupplier = supplierRepo.findById(supplierDto.getSupVAT());

        if (existingSupplier.isPresent()) {
            // Existing supplier - update details
            supplier = existingSupplier.get();
            supplier.setSupName(supplierDto.getSupName());
            supplier.setSupAddress(supplierDto.getSupAddress());
            supplier.setSupEmail(supplierDto.getSupEmail());
            supplier.setSupAccountNumber(supplierDto.getSupAccountNumber());
            supplier.setSupAccountBranch(supplierDto.getSupAccountBranch());
        } else {
            // New supplier - create from DTO
            supplier = modelMapper.map(supplierDto, Supplier.class);
        }

        // Save supplier (will update if exists due to @Id)
        supplier = supplierRepo.save(supplier);

        // Create the order
        PurchaseOrders order = modelMapper.map(purchaseOrderDto, PurchaseOrders.class);
        order.setSupplier(supplier);
        order.setStatus("PENDING");

        PurchaseOrders savedOrder = purchaseOrderRepository.save(order);
        return modelMapper.map(savedOrder, PurchaseOrderDto.class);
    }

    @Transactional
    public boolean deletePendingOrder(Integer poNumber) {
        int rowsAffected = purchaseOrderRepository.deleteIfPending(poNumber);
        return rowsAffected > 0;
    }

    public byte[] generatePdf(Integer poNumber) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font sectionHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            // Top-right: INVOICE
            Paragraph invoiceTitle = new Paragraph("INVOICE", titleFont);
            invoiceTitle.setAlignment(Element.ALIGN_RIGHT);
            document.add(invoiceTitle);
            document.add(new Paragraph("\n"));

            // Fetch order data
            PurchaseOrders order = purchaseOrderRepository.findByPoNumber(poNumber);

            // --- ISSUED TO ---
            document.add(new Paragraph("ISSUED TO:", sectionHeaderFont));
            document.add(new Paragraph(order.getSupplier().getSupName(), normalFont));
            document.add(new Paragraph(order.getSupplier().getSupAddress(), normalFont));
            document.add(new Paragraph("VAT No: " + order.getSupplier().getSupVat(), normalFont));
            document.add(new Paragraph("\n"));

            // --- PAY TO ---
            document.add(new Paragraph("PAY TO:", sectionHeaderFont));
            document.add(new Paragraph("Your Company Name", normalFont));
            document.add(new Paragraph("Your Company Address", normalFont));
            document.add(new Paragraph("Bank Account No: 0123 4567 8901", normalFont));
            document.add(new Paragraph("\n"));

            // --- INVOICE DETAILS ---
            document.add(new Paragraph("INVOICE NO: " + order.getPoNumber(), normalFont));
            document.add(new Paragraph("DATE: " + LocalDate.now().toString(), normalFont));
            document.add(new Paragraph("DUE DATE: " + LocalDate.now().plusDays(30).toString(), normalFont));
            document.add(new Paragraph("\n"));

            // --- ITEM DETAILS ---
            document.add(new Paragraph("DESCRIPTION", sectionHeaderFont));
            document.add(new Paragraph("Item Code: " + order.getItemCode().getItemCode(), normalFont));
            document.add(new Paragraph("Item Name: " + order.getItemCode().getItemName(), normalFont));
            document.add(new Paragraph("Quantity: " + order.getQuantity(), normalFont));
            document.add(new Paragraph("Unit Price: LKR " + order.getRate(), normalFont));
            document.add(new Paragraph("Total: LKR " + order.getTotalAmount(), normalFont));
            document.add(new Paragraph("\n"));

            // --- TOTALS ---
            double subtotal = order.getTotalAmount();
            double tax = subtotal * 0.10;
            double total = subtotal + tax;

            document.add(new Paragraph("SUBTOTAL: LKR " + String.format("%.2f", subtotal), boldFont));
            document.add(new Paragraph("TAX (10%): LKR " + String.format("%.2f", tax), boldFont));
            document.add(new Paragraph("TOTAL: LKR " + String.format("%.2f", total), titleFont));

            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("_________________________", normalFont));
            document.add(new Paragraph("Authorized Signature", normalFont));

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    public PurchaseOrderDto getOrderById(Integer poNumber) {
        PurchaseOrders order = purchaseOrderRepository.findById(poNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with PO Number: " + poNumber));

        PurchaseOrderDto purchaseOrderDto = modelMapper.map(order, PurchaseOrderDto.class);

        // Combine item code and name for the dropdown selection
        purchaseOrderDto.setItemSelection(order.getItemCode() + " - " + order.getItemCode().getItemName());

        return purchaseOrderDto;
    }

    public List<PurchaseOrderDto> getAllOrders() {
        List<PurchaseOrders> orders = purchaseOrderRepository.findAll();
        return orders.stream()
                .map(order -> {
                    PurchaseOrderDto dto = modelMapper.map(order, PurchaseOrderDto.class);
                    // Format item for display
                    dto.setItemDisplay(order.getItemCode() + " - " + order.getItemCode().getItemName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<PurchaseOrderDto> getFilteredOrders(String status, LocalDate startDate, LocalDate endDate) {
        // Create base query specification
        Specification<PurchaseOrders> spec = Specification.where(null);

        // Add status filter if provided
        if (status != null && !status.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("status")), status.toLowerCase()));
        }

        // Add date range filters if provided
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("orderDate"),
                    startDate.atStartOfDay()));
        }

        if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("orderDate"),
                    endDate.atTime(23, 59, 59)));
        }

        // Execute query and convert results to DTOs
        List<PurchaseOrders> filteredOrders = purchaseOrderRepository.findAll((Sort) spec);

        return filteredOrders.stream()
                .map(order -> {
                    PurchaseOrderDto dto = modelMapper.map(order, PurchaseOrderDto.class);
                    // Format item for display
                    dto.setItemDisplay(order.getItemCode() + " - " + order.getItemCode().getItemName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public PurchaseOrderDto updatePurchaseOrderByPoNumber(int poNumber, PurchaseOrderDto purchaseOrderDto) {
        // 1. Fetch existing order with item JOIN FETCH to avoid lazy loading issues
        PurchaseOrders existingOrder = purchaseOrderRepository.findByPoNumberWithItem(poNumber);
        if (existingOrder == null) {
            throw new IllegalArgumentException("Order not found for PO Number: " + poNumber);
        }

        // 2. Ensure only PENDING orders are updated
        if (!"PENDING".equalsIgnoreCase(existingOrder.getStatus())) {
            throw new IllegalStateException("Only PENDING orders can be updated");
        }

        // 3. Update supplier (reuse existing or fetch)
        SupplierDto supplierDto = purchaseOrderDto.getSupplier();
        Supplier supplier = supplierRepo.findById(supplierDto.getSupVAT())
                .orElse(new Supplier());

        supplier.setSupVat(supplierDto.getSupVAT());
        supplier.setSupName(supplierDto.getSupName());
        supplier.setSupAddress(supplierDto.getSupAddress());
        supplier.setSupEmail(supplierDto.getSupEmail());
        supplier.setSupAccountNumber(supplierDto.getSupAccountNumber());
        supplier.setSupAccountBranch(supplierDto.getSupAccountBranch());

        supplier = supplierRepo.save(supplier);

        // 4. Update the linked Stock item
        Stocks item = stocksRepository.findById(
                purchaseOrderDto.getItemCode().getItemCode()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Item not found with code: " + purchaseOrderDto.getItemCode().getItemCode()
        ));

        // 5. Set updated fields
        existingOrder.setSupplier(supplier);
        existingOrder.setItemCode(item); // Set the entire Stocks entity
        existingOrder.setQuantity(purchaseOrderDto.getQuantity());
        existingOrder.setRate(purchaseOrderDto.getRate());
        existingOrder.setTotalAmount(purchaseOrderDto.getTotalAmount());

        if (purchaseOrderDto.getDate() != null) {
            existingOrder.setDate(purchaseOrderDto.getDate());
        }

        if (purchaseOrderDto.getStatus() != null) {
            existingOrder.setStatus(purchaseOrderDto.getStatus());
        }

        // 6. Save and return
        PurchaseOrders savedOrder = purchaseOrderRepository.save(existingOrder);
        PurchaseOrderDto resultDto = modelMapper.map(savedOrder, PurchaseOrderDto.class);

        // Set the combined item display string
        resultDto.setItemDisplay(
                savedOrder.getItemCode().getItemCode() + " - " + savedOrder.getItemCode().getItemName());

        return resultDto;
    }

    @Autowired
    private SellOrderRepo sellOrderRepo;

    @Autowired
    private CustomerRepo customerRepo;

    // Method to get all available item options for dropdown
    public List<String> getSellItemOptions() {
        return Arrays.asList(
                "S001 - Product A",
                "S002 - Product B",
                "S003 - Product C",
                "S004 - Product D",
                "S005 - Product E");
    }

    public SellOrderDto addSellOrder(SellOrderDto sellOrderDto) {
        // Validate input
        if (sellOrderDto.getCustomer() == null) {
            throw new IllegalArgumentException("Customer information is required");
        }

        // Handle customer - create new or update existing
        Customer customer = modelMapper.map(sellOrderDto.getCustomer(), Customer.class);
        customer = customerRepo.save(customer);

        // Create the order
        SellOrders order = modelMapper.map(sellOrderDto, SellOrders.class);
        order.setCustomer(customer);
        order.setStatus("PENDING");

        if (order.getDate() == null) {
            order.setDate(LocalDate.now());
        }

        SellOrders savedOrder = sellOrderRepo.save(order);
        return modelMapper.map(savedOrder, SellOrderDto.class);
    }

    public List<SellOrderDto> getAllSellOrders() {
        List<SellOrders> orders = sellOrderRepo.findAll();
        return orders.stream()
                .map(order -> modelMapper.map(order, SellOrderDto.class))
                .collect(Collectors.toList());
    }

    public List<SellOrderDto> getFilteredSellOrders(String status, LocalDate startDate, LocalDate endDate) {
        Specification<SellOrders> spec = Specification.where(null);

        if (status != null && !status.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("status")), status.toLowerCase()));
        }

        if (startDate != null) {
            spec = spec
                    .and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("orderDate"), startDate.atStartOfDay()));
        }

        if (endDate != null) {
            spec = spec
                    .and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("orderDate"), endDate.atTime(23, 59, 59)));
        }

        List<SellOrders> filteredOrders = sellOrderRepo.findAll(spec, Sort.by(Sort.Direction.DESC, "orderDate"));
        return filteredOrders.stream()
                .map(order -> modelMapper.map(order, SellOrderDto.class))
                .collect(Collectors.toList());
    }

    public SellOrderDto updateSellOrderBySoNumber(int soNumber, SellOrderDto sellOrderDto) {
        // 1. Fetch existing order with item JOIN FETCH
        SellOrders existingOrder = sellOrderRepo.findBySoNumberWithItem(soNumber)
                .orElseThrow(() -> new IllegalArgumentException("Sell order not found for SO Number: " + soNumber));

        // 2. Only allow updates to PENDING orders
        if (!"PENDING".equalsIgnoreCase(existingOrder.getStatus())) {
            throw new IllegalStateException("Only PENDING sell orders can be updated");
        }

        // 3. Update customer (reuse or save new)
        CustomerDto customerDto = sellOrderDto.getCustomer();
        Customer customer = customerRepo.findById(customerDto.getCustomerVat())
                .orElse(new Customer());

        customer.setCusName(customerDto.getCustomerName());
        customer.setCusEmail(customerDto.getCustomerEmail());
        customer.setCusAddress(customerDto.getCustomerAddress());
        customer = customerRepo.save(customer);

        // 4. Update the linked Stock item
        Stocks item = stocksRepository.findById(sellOrderDto.getItemCode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Item not found with code: " + sellOrderDto.getItemCode()));

        // 5. Set updated fields
        existingOrder.setCustomer(customer);
        existingOrder.setItemCode(item); // Set the entire Stocks entity
        existingOrder.setQuantity(sellOrderDto.getQuantity());
        existingOrder.setRate(sellOrderDto.getRate());
        existingOrder.setTotalAmount(sellOrderDto.getTotalAmount());

        if (sellOrderDto.getOrderDate() != null) {
            existingOrder.setDate(sellOrderDto.getOrderDate());
        }

        if (sellOrderDto.getStatus() != null) {
            existingOrder.setStatus(sellOrderDto.getStatus());
        }

        // 6. Save and return
        SellOrders savedOrder = sellOrderRepo.save(existingOrder);
        SellOrderDto resultDto = modelMapper.map(savedOrder, SellOrderDto.class);

        // Set the combined item display string
        resultDto.setItemDisplay(
                savedOrder.getItemCode().getItemCode() + " - " + savedOrder.getItemCode().getItemName());

        return resultDto;
    }

    @Transactional
    public boolean deletePendingSellOrder(Integer soNumber) {
        SellOrders existingOrder = sellOrderRepo.findById(soNumber)
                .orElse(null);

        if (existingOrder == null) {
            throw new IllegalArgumentException("Sell order not found for SO Number: " + soNumber);
        }

        if (!"PENDING".equalsIgnoreCase(existingOrder.getStatus())) {
            return false; // Only PENDING orders can be deleted
        }

        sellOrderRepo.deleteById(soNumber);
        return true;
    }

    public byte[] generateSellPdf(Integer soNumber) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font sectionHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            // Title
            Paragraph title = new Paragraph("SALES ORDER", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            // Fetch order data
            SellOrders order = sellOrderRepo.findById(soNumber)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Customer details
            document.add(new Paragraph("CUSTOMER:", sectionHeaderFont));

            document.add(new Paragraph("\n"));

            // Order details
            document.add(new Paragraph("ORDER DETAILS:", sectionHeaderFont));
            document.add(new Paragraph("SO Number: " + order.getSoNumber(), normalFont));
            document.add(new Paragraph("Date: " + order.getDate(), normalFont));
            document.add(new Paragraph("Status: " + order.getStatus(), normalFont));
            document.add(new Paragraph("\n"));

            // Item details
            document.add(new Paragraph("ITEM DETAILS:", sectionHeaderFont));
            document.add(new Paragraph("Item Code: " + order.getItemCode().getItemCode(), normalFont));
            document.add(new Paragraph("Item Name: " + order.getItemCode().getItemName(), normalFont));
            document.add(new Paragraph("Quantity: " + order.getQuantity(), normalFont));
            document.add(new Paragraph("Unit Price: $" + order.getRate(), normalFont));
            document.add(new Paragraph("Total Amount: $" + order.getTotalAmount(), normalFont));
            document.add(new Paragraph("\n"));

            // Footer
            document.add(new Paragraph("Thank you for your business!", normalFont));
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("_________________________", normalFont));
            document.add(new Paragraph("Authorized Signature", normalFont));

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    public SellOrderDto getSellOrderBySoNumber(int soNumber) {
        SellOrders order = sellOrderRepo.findById(soNumber)
                .orElseThrow(() -> new RuntimeException("Sell order not found with SO Number: " + soNumber));

        SellOrderDto sellOrderDto = modelMapper.map(order, SellOrderDto.class);

        // Combine item code and name for the dropdown selection
        sellOrderDto.setItemDisplay(order.getItemCode() + " - " + order.getItemCode().getItemName());

        return sellOrderDto;
    }

    @Service
    public class EmailService {
        // Proper java.util.logging.Logger
        private static final Logger logger = Logger.getLogger(EmailService.class.getName());

        @Autowired
        private JavaMailSender javaMailSender;

        public void sendEmail(String to, String subject, String body) throws MailException {
            try {
                logger.info("Attempting to send email to: " + to);

                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body);

                javaMailSender.send(message);
                logger.info("Email sent successfully to: " + to);

            } catch (MailException e) {
                logger.severe("Failed to send email to " + to + ": " + e.getMessage());
                throw e; // Re-throw to be handled by controller
            }
        }
    }

}
