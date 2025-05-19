package com.sierra.inventra.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.sierra.inventra.dto.InventoryDto;
import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.model.*;
import com.sierra.inventra.repo.*;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class SKService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TransactionRepo transactionRepo;

    @Autowired
    private StockRepo stockRepo;

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private InventoryRepo inventoryRepo;

    @Autowired
    private RejectRepo rejectRepo;

    @Value("${gemini.api.key}")
    private String geminiKey;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    public SKService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public List<PurchaseOrderDto> getSettledOrders() {

        List<PurchaseOrders> settledOrders  = purchaseOrderRepo.findByStatus("SETTLED");                //get all orders from the ConfirmOrder table
        List<PurchaseOrderDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both Orders and ConfirmOrders table

        for (PurchaseOrders settle  : settledOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto settleDto = new PurchaseOrderDto();

            // Map simple fields from PurchaseOrders
            settleDto.setPoNumber(settle.getPoNumber());
            settleDto.setQuantity(settle.getQuantity());
            settleDto.setRate(settle.getRate());
            settleDto.setTotalAmount(settle.getTotalAmount());
            settleDto.setDate(settle.getDate());
            settleDto.setStatus(settle.getStatus());


            // Map fields from related Supplier
            Supplier supplier = settle.getSupplier();
            if (supplier != null) {
                settleDto.setSupVAT(supplier.getSupVat());
                settleDto.setSupName(supplier.getSupName());
                settleDto.setSupAddress(supplier.getSupAddress());

            }

            // Map fields from related Stocks
            Stocks item = settle.getItemCode();
            if (item != null) {
                settleDto.setItemCode(item.getItemCode());
                settleDto.setItemName(item.getItemName());
            }

            result.add(settleDto);
        }

        return result;
    }


    public List<StockDto> getStocks() {
        List<Stocks> stocks = stockRepo.findAll();
        return modelMapper.map(stocks, new TypeToken<List<StockDto>>() {
        }.getType());
    }


    public StockDto addItem(StockDto stockDto) {
        stockRepo.save(modelMapper.map(stockDto, Stocks.class));
        return stockDto;
    }

    public StockDto updateStocks(StockDto stockDto, int itemCode) {
        Stocks existingStock = stockRepo.findById(itemCode)
                .orElseThrow(() -> new RuntimeException("Stock item not found with itemCode: " + itemCode));

        existingStock.setItemName(stockDto.getItemName());
        existingStock.setInStock(stockDto.getInStock());
        existingStock.setMaxStock(stockDto.getMaxStock ());


        Stocks updatedStock = stockRepo.save(existingStock);
        return modelMapper.map(updatedStock, StockDto.class);
    }

    public void deleteStock(int itemCode) {
        stockRepo.deleteById(itemCode);
    }



    @Transactional
    public String finalizeOrder(int poNumber, LocalDate date) {
        try {

            //Use getTransactionAndOrderByPoNumber() function to get the transaction and order details for the given poNumber
            List<Object> result = getTransactionAndOrderByPoNumber(poNumber);
            Transactions transaction = (Transactions) result.get(0);
            PurchaseOrders order = (PurchaseOrders) result.get(1);


            //Update the status of the Order table as FINALIZED
            order.setStatus("FINALIZED");
            purchaseOrderRepo.save(order);

            //Update the Stock table
            Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();
            stock.setInStock(stock.getInStock() + order.getQuantity());
//          order.setlastUpdated(date);
            stockRepo.save(stock);


            //Map the orders to Inventory table
            Inventory inventory = new Inventory();
            inventory.setItemCode(order);
            inventory.setPurchaseOrder(order);
            inventory.setDate(date);
            inventoryRepo.save(inventory);



            return "Order " + poNumber + " has been SETTLED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }
    }


    @Transactional
    public String rejectOrder(int poNumber, LocalDate date){

        try {

            //Use getTransactionAndOrderByPoNumber() function to get the transaction and order details for the given poNumber
            List<Object> result = getTransactionAndOrderByPoNumber(poNumber);
            Transactions transaction = (Transactions) result.get(0);
            PurchaseOrders order = (PurchaseOrders) result.get(1);


            //Update the status of the Order table as REJECTED
            order.setStatus("REJECTED");
            purchaseOrderRepo.save(order);

            // Map the order to RejectOrders and set additional fields
            RejectOrders rejectOrder = new RejectOrders();

            rejectOrder.setRejectedBy("SK");   //Set the person rejecting the order

            rejectOrder.setPurchaseOrder(order);
            rejectOrder.setDate(date);
            rejectRepo.save(rejectOrder);





            return "Order " + poNumber + " has been REJECTED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }




    }

    public void rejectReason(int poNumber, String reason) {
        // find the order by poNumber
        List<RejectOrders> rjOrders = rejectRepo.findByPurchaseOrder_PoNumber(poNumber);
        if (rjOrders.isEmpty()) {
            throw new RuntimeException("Order " + poNumber + " not found");
        }

        RejectOrders rjOrder = rjOrders.get(0);
        PurchaseOrders order = rjOrder.getPurchaseOrder();
        if (order == null) {
            throw new RuntimeException("PurchaseOrder(FK) not linked to RejectOrder");
        }

        // No need to look up again - just use the rjOrder we already have
        rjOrder.setReason(reason);
        rejectRepo.save(rjOrder);
    }




    public String generateAIRejectionReason(int poNumber) {

        //Use getTransactionAndOrderByPoNumber() function to get the transaction and order details for the given poNumber
        List<Object> result = getTransactionAndOrderByPoNumber(poNumber);
        PurchaseOrders order = (PurchaseOrders) result.get(1);

        //Retrieving the stock table details from the respective item code of the order
        Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();

        String prompt = String.format(
                "Assume that you are the StoreKeeper in this inventory project."
                        + "Please note that this is a purchase order and you are expecting the items to store at the warehouse"
                        + "You should do the following\n"
                        + "1. Find if theres a reason to reject this order\n"
                        + "2. If theres a reason generate a small massage"
                        + "3. If theres no reasons to reject this order just return 'Couldn't find any reasons' (DONT WRITE ANYTHING ELSE)\n"
                        + "Here are the current purchase order details for the order #%d,\n"
                        + "-Item Name: %s\n"
                        + "-Item Code: %d\n"
                        + "-Item Quantity: %d\n\n"
                        + "Here are the current stock details for the above Item,\n"
                        + "-Item Code: %d\n"
                        + "-Item Name: %s\n"
                        + "-Maximum stock for the Item : %d\n"
                        + "-Current stock: %d\n\n"
                        + "Now find out if theres any data mismatches or rejections that could happen after analysing the given details"
                        + "(Do calculations if needed)\n)."
                        + "Generate a professional rejection reason by analysing the given details.\n "
                        + "If theres no reason to reject this order please just return this sentence 'Couldn't find any reasons'"
                        + "Focus on inventory constraints. Be concise and should be able to deliver the response within a one paragraph (Maximum 3 sentence).",
                order.getPoNumber(),
                order.getItemCode().getItemName(),
                order.getItemCode().getItemCode(),
                order.getQuantity(),

                stock.getItemCode(),
                stock.getItemName(),
                stock.getMaxStock(),
                stock.getInStock()


        );

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + geminiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String requestBody = String.format("""
            {
                "contents": [{
                    "parts": [{
                        "text": "%s"
                    }]
                }],
                "generationConfig": {
                    "temperature": 0.7,
                    "maxOutputTokens": 100
                }
            }""", prompt.replace("\"", "\\\""));

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    String.class
            );
            // Parse response (using Jackson)
            JsonNode root = new ObjectMapper().readTree(response.getBody());
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        }  catch (Exception e) {
            e.printStackTrace();
            return "Error generating reason: " + e.getMessage();
        }
    }

    private List<Object> getTransactionAndOrderByPoNumber(int poNumber) {
        List<Transactions> transactions = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);
        if (transactions.isEmpty()) {
            throw new RuntimeException("Order " + poNumber + " not found");
        }

        Transactions transaction = transactions.get(0);
        PurchaseOrders order = transaction.getPurchaseOrder();
        if (order == null) {
            throw new RuntimeException("PurchaseOrder not linked to ConfirmOrder");
        }

        return Arrays.asList(transaction, order);
    }


    public byte[] generatePdf(int poNumber) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            // Add title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Good Receive Note", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            // Fetch products from the database
//            List<PurchaseOrders> products = orderRepo.findAll();
            PurchaseOrders order = purchaseOrderRepo.findById(poNumber).orElseThrow();

            // Create a table
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            table.setWidths(new float[]{1f, 3f, 1f, 2f, 1f, 1f, 1f});

            // Add table headers
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            String[] headers = {
                    "PO Number", "Supplier Name", "Supplier Address", "Supplier VAT Number",
                    "Item Code", "Item Name", "Quantity", "Rate(LKR)", "Total Amount(LKR)"
            };

            // Add data row
            Object[] rowData = {
                    order.getPoNumber(),
//                    order.getSupName(),
                    order.getItemCode(),
//                    order.getItemName(),
                    order.getQuantity(),
                    order.getRate(),
                    order.getTotalAmount()
            };


            for (Object value : rowData) {
                table.addCell(value != null ? value.toString() : "N/A");
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();

    }

    public List<InventoryDto> getInventory() {
        List<Inventory> inventoryMov = inventoryRepo.findAll();
        List<InventoryDto> result = new ArrayList<>();

        for (Inventory inv : inventoryMov) {
            InventoryDto invdto = new InventoryDto();


            // Map nested objects with null checks
            if (inv.getPurchaseOrder() != null) {
                PurchaseOrders order = inv.getPurchaseOrder();
                invdto.setQuantity(order.getQuantity());
                invdto.setPoNumber(order.getPoNumber());

                if (order.getSupplier() != null) {
                    invdto.setSupName(order.getSupplier().getSupName());
                }

                if (order.getItemCode() != null) {
                    invdto.setItemName(order.getItemCode().getItemName());
                }
            }

            result.add(invdto);
        }

        return result;
    }











}