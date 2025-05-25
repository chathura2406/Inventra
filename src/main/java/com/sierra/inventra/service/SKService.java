package com.sierra.inventra.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.sierra.inventra.dto.InventoryDto;
import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.StockDto;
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
    private SellOrderRepo sellOrderRepo;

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

        List<PurchaseOrders> settledPurchaseOrders  = purchaseOrderRepo.findByStatus("SETTLED");                //get all orders from the ConfirmOrder table
        List<SellOrders> settledSellOrders = sellOrderRepo.findByStatus("SETTLED");

        List<PurchaseOrderDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both Orders and ConfirmOrders table

        for (PurchaseOrders pSettle  : settledPurchaseOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto pSettleDto = new PurchaseOrderDto();

            // Map simple fields from PurchaseOrders
            pSettleDto.setPoNumber(pSettle.getPoNumber());
            pSettleDto.setQuantity(pSettle.getQuantity());
            pSettleDto.setRate(pSettle.getRate());
            pSettleDto.setTotalAmount(pSettle.getTotalAmount());
            pSettleDto.setDate(pSettle.getDate());
            pSettleDto.setStatus(pSettle.getStatus());


            // Map fields from a related Supplier
            Supplier supplier = pSettle.getSupplier();
            if (supplier != null) {
                pSettleDto.setSupVat(supplier.getSupVat());
                pSettleDto.setSupName(supplier.getSupName());
                pSettleDto.setSupAddress(supplier.getSupAddress());

            }

            // Map fields from related Stocks
            Stocks item = pSettle.getItemCode();
            if (item != null) {
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(item.getItemCode());
                stockDto.setItemName(item.getItemName());

                pSettleDto.setItemCode(stockDto); // Assuming setItemCode expects StockDto
            }


            result.add(pSettleDto);
        }

        for (SellOrders sSettle  : settledSellOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto sSettleDto = new PurchaseOrderDto();


            // Map simple fields from PurchaseOrders
            sSettleDto.setSoNumber(sSettle.getSoNumber());
            sSettleDto.setQuantity(sSettle.getQuantity());
            sSettleDto.setRate(sSettle.getRate());
            sSettleDto.setTotalAmount(sSettle.getTotalAmount());
            sSettleDto.setDate(sSettle.getDate());
            sSettleDto.setStatus(sSettle.getStatus());


            // Map fields from a related Supplier
            Customer customer = sSettle.getCustomer();
            if (customer != null) {
                sSettleDto.setCusVat(customer.getCusVat());
                sSettleDto.setCusName(customer.getCusName());
                sSettleDto.setCusAddress(customer.getCusAddress());

            }

            // Map fields from related Stocks
            Stocks item = sSettle.getItemCode();
            if (item != null) {
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(item.getItemCode());
                stockDto.setItemName(item.getItemName());

                sSettleDto.setItemCode(stockDto); // Assuming setItemCode expects StockDto
            }

            result.add(sSettleDto);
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

            // Find the order by poNumber
            List<Transactions> settleOrders = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);

            if (settleOrders.isEmpty()) {
                settleOrders = transactionRepo.findBySellOrder_SoNumber(poNumber);

                if (settleOrders.isEmpty()) {
                    return "Order " + poNumber + " not found";
                }
            }

            Transactions settleOrder = settleOrders.get(0);
            Transactions.orderType type = settleOrder.getType();

            if (type == Transactions.orderType.P) {
                PurchaseOrders order = settleOrder.getPurchaseOrder();
                if (order == null) {
                    return "PurchaseOrder not linked to ConfirmOrder";
                }

                order.setStatus("FINALIZED");
                purchaseOrderRepo.save(order);

                //Update the Stock table
                Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();
                stock.setInStock(stock.getInStock() + order.getQuantity());
                //    order.setlastUpdated(date);
                stockRepo.save(stock);


                //Map the orders to Inventory table
                Inventory inventory = new Inventory();
                inventory.setItemCode(order.getItemCode());
                inventory.setDate(date);
                inventory.setPurchaseOrder(order);
                inventory.setType(Inventory.orderType.P);

                inventoryRepo.save(inventory);



                return "Order " + poNumber + " has been SETTLED.";

            }else if (type == Transactions.orderType.S) {
                SellOrders order = settleOrder.getSellOrder();
                if (order == null) {
                    return "SellOrder not linked to ConfirmOrder";
                }

                order.setStatus("FINALIZED");
                sellOrderRepo.save(order);

                //Update the Stock table
                Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();
                stock.setInStock(stock.getInStock() - order.getQuantity());
                //    order.setlastUpdated(date);
                stockRepo.save(stock);


                //Map the orders to Inventory table
                Inventory inventory = new Inventory();
                inventory.setItemCode(order.getItemCode());
                inventory.setDate(date);
                inventory.setSellOrder(order);
                inventory.setType(Inventory.orderType.S);

                inventoryRepo.save(inventory);


                return "Sales Order " + poNumber + " has been SETTLED.";

            } else {
                return "Unknown order type for order " + poNumber;
            }



        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }
    }


    @Transactional
    public String rejectOrder(int poNumber, LocalDate date){

        try {


            // Find the order by poNumber (could be PO or SO)
            List<Transactions> settleOrders = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);

            if (settleOrders.isEmpty()) {
                settleOrders = transactionRepo.findBySellOrder_SoNumber(poNumber);

                if (settleOrders.isEmpty()) {
                    return "Order " + poNumber + " not found";
                }
            }

            Transactions settleOrder = settleOrders.get(0);
            Transactions.orderType type = settleOrder.getType();

            if(type == Transactions.orderType.P) {
                PurchaseOrders order = settleOrder.getPurchaseOrder();
                if (order == null) {
                    return "PurchaseOrder not linked to ConfirmOrder";
                }

                //Update the status of the Order table as REJECTED
                order.setStatus("REJECTED");
                purchaseOrderRepo.save(order);

                // Map the order to RejectOrders and set additional fields
                RejectOrders rejectOrder = new RejectOrders();

                rejectOrder.setRejectedBy("SK");   //Set the person rejecting the order

                rejectOrder.setPurchaseOrder(order);
                rejectOrder.setDate(date);
                rejectOrder.setOrderType(RejectOrders.orderType.P);

                rejectRepo.save(rejectOrder);


                return "Order " + poNumber + " has been REJECTED.";
            } else if (type == Transactions.orderType.S) {
                SellOrders order = settleOrder.getSellOrder();
                if (order == null) {
                    return "SellOrder not linked to ConfirmOrder";
                }

                //Update the status of the Order table as REJECTED
                order.setStatus("REJECTED");
                sellOrderRepo.save(order);

                // Map the order to RejectOrders and set additional fields
                RejectOrders rejectOrder = new RejectOrders();

                rejectOrder.setRejectedBy("SK");   //Set the person rejecting the order

                rejectOrder.setSellOrder(order);
                rejectOrder.setDate(date);
                rejectOrder.setOrderType(RejectOrders.orderType.S);

                rejectRepo.save(rejectOrder);


                return "Order " + poNumber + " has been REJECTED.";
            } else {
                return "Unknown order type for order " + poNumber;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }


    }

    public void rejectReason(int poNumber, String reason) {
        // find the order by poNumber
        // find the reject record by order number
        List<RejectOrders> rjOrders = rejectRepo.findByPurchaseOrder_PoNumber(poNumber);
        if (rjOrders.isEmpty()) {
            rjOrders = rejectRepo.findBySellOrder_SoNumber(poNumber);
            if (rjOrders.isEmpty()) {
                throw new RuntimeException("Order " + poNumber + " not found in rejection records");
            }
        }

        RejectOrders rjOrder = rjOrders.get(0);

        if (rjOrder.getPurchaseOrder() != null) {
            // Purchase Order rejection
            rjOrder.setReason(reason);
            rejectRepo.save(rjOrder);
        } else if (rjOrder.getSellOrder() != null) {
            // Sales Order rejection
            rjOrder.setReason(reason);
            rejectRepo.save(rjOrder);
        } else {
            throw new RuntimeException("RejectOrder not linked to any order type (Purchase or Sales)");
        }
    }




    public String generateAIRejectionReason(int poNumber) {
        try {
            // Find the transaction linked to the order number
            List<Transactions> settleOrders = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);

            if (settleOrders.isEmpty()) {
                settleOrders = transactionRepo.findBySellOrder_SoNumber(poNumber);
                if (settleOrders.isEmpty()) {
                    return "Order " + poNumber + " not found";
                }
            }

            Transactions settleOrder = settleOrders.get(0);
            Transactions.orderType type = settleOrder.getType(); // Enum type

            String prompt;

            if (type == Transactions.orderType.P) {
                PurchaseOrders order = settleOrder.getPurchaseOrder();
                Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();

                prompt = String.format(
                        "Assume that you are the StoreKeeper in this inventory project. "
                                + "This is a *purchase order* and you're expecting items to be stored in the warehouse. "
                                + "1. Find if there's a reason to reject this order.\n"
                                + "2. If yes, generate a short message.\n"
                                + "3. If no, just return 'Couldn't find any reasons'.\n\n"
                                + "Purchase Order #%d:\n"
                                + "- Item Name: %s\n"
                                + "- Item Code: %d\n"
                                + "- Quantity Ordered: %d\n\n"
                                + "Stock Details:\n"
                                + "- Max Stock: %d\n"
                                + "- Current Stock: %d\n\n"
                                + "Now analyze and find if any inventory constraint justifies rejection. "
                                + "Only return either a brief reason or 'Couldn't find any reasons'.",
                        order.getPoNumber(),
                        order.getItemCode().getItemName(),
                        order.getItemCode().getItemCode(),
                        order.getQuantity(),
                        stock.getMaxStock(),
                        stock.getInStock()
                );

            } else if (type == Transactions.orderType.S) {
                SellOrders order = settleOrder.getSellOrder();
                Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).get();

                prompt = String.format(
                        "Assume you are the StoreKeeper in this inventory system. "
                                + "This is a *sales order* and items are expected to be dispatched from the warehouse. "
                                + "1. Check if there is any reason to reject this order.\n"
                                + "2. If yes, generate a short rejection message.\n"
                                + "3. If no, just return 'Couldn't find any reasons'.\n\n"
                                + "Sales Order #%d:\n"
                                + "- Item Name: %s\n"
                                + "- Item Code: %d\n"
                                + "- Quantity Ordered: %d\n\n"
                                + "Stock Details:\n"
                                + "- Current Stock: %d\n"
                                + "- Max Stock: %d\n\n"
                                + "Now analyze and give a short, professional rejection reason if applicable. "
                                + "Otherwise, return 'Couldn't find any reasons'.",
                        order.getSoNumber(),
                        order.getItemCode().getItemName(),
                        order.getItemCode().getItemCode(),
                        order.getQuantity(),
                        stock.getInStock(),
                        stock.getMaxStock()
                );

            } else {
                return "Unsupported order type.";
            }

            // Send prompt to Gemini API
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

            JsonNode root = new ObjectMapper().readTree(response.getBody());
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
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
                    invdto.setItemCode(order.getItemCode().getItemCode());
                    invdto.setItemName(order.getItemCode().getItemName());
                }
            } else if (inv.getSellOrder() != null) {
                SellOrders order = inv.getSellOrder();
                invdto.setQuantity(order.getQuantity());
                invdto.setSoNumber(order.getSoNumber());

                if (order.getCustomer() != null) {
                    invdto.setCusName(order.getCustomer().getCusName());
                }

                if (order.getItemCode() != null) {
                    invdto.setItemCode(order.getItemCode().getItemCode());
                    invdto.setItemName(order.getItemCode().getItemName());
                }

            }

            result.add(invdto);
        }

        return result;
    }











}