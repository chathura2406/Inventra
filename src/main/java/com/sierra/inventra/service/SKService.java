package com.sierra.inventra.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sierra.inventra.dto.ConfirmOrdersDto;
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

import java.time.LocalDate;
import java.util.ArrayList;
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
    private OrderRepo orderRepo;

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


    public List<TransactionsDto> getSettledOrders() {
        List<Transactions> settledOrders = transactionRepo.findAll();                   //get all orders from the transaction table
        List<TransactionsDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both Orders and transaction table

        for (Transactions settle : settledOrders) {                                     //Looping through every order in the transaction List
            TransactionsDto settleDto = modelMapper.map(settle, TransactionsDto.class);

            // Fetch related order details using a foreign key
            Orders order = settle.getPurchaseOrder();

            if (order != null) {
                settleDto.setSupName(order.getSupName());
                settleDto.setItemName(order.getItemName());
                settleDto.setTotalAmount(order.getTotalAmount());
                settleDto.setQuantity(order.getQuantity());
                settleDto.setPoNumber(order.getPoNumber());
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


    @Transactional
    public String finalizeOrder(int poNumber, LocalDate date) {
        try {
            //find the order by poNumber
            List<Transactions> transactions = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);
            if (transactions.isEmpty()) {
                return "Order " + poNumber + " not found";
            }

            Transactions transaction = transactions.get(0);
            Orders order = transaction.getPurchaseOrder();
            if (order == null) {
                return "PurchaseOrder not linked to ConfirmOrder";
            }

            //Update the status of the Order table as FINALIZED
            order.setStatus("FINALIZED");
            orderRepo.save(order);

            //Update the Stock table
            Stocks stock = stockRepo.findById(order.getItemCode()).get();
            stock.setItemCode(order.getItemCode());
            stock.setInStock(stock.getInStock() + order.getQuantity());
//          order.setlastUpdated(date);
            stockRepo.save(stock);


            //Map the orders to Inventory table
            Inventory inventory = new Inventory();
            inventory.setItemCode(order);
            inventory.setPurchaseOrder(order);
            inventory.setDate(date);
            inventoryRepo.save(inventory);

            //Delete the order from the transaction table
            transactionRepo.delete(transaction);

            return "Order " + poNumber + " has been SETTLED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }
    }


    @Transactional
    public String rejectOrder(int poNumber){

        try {
            //find the order by poNumber
            List<Transactions> transactions = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);
            if (transactions.isEmpty()) {
                return "Order " + poNumber + " not found";
            }

            //get the relevant details from the order table
            Transactions transaction = transactions.get(0);
            Orders order = transaction.getPurchaseOrder();
            if (order == null) {
                return "PurchaseOrder not linked to ConfirmOrder";
            }

            //Update the status of the Order table as REJECTED
            order.setStatus("REJECTED");
            orderRepo.save(order);

            // Map the order to RejectOrders and set additional fields
            RejectOrders rejectOrder = new RejectOrders();

            rejectOrder.setRejectedBy("SK");   //Set the person rejecting the order

            rejectOrder.setPurchaseOrder(order);
//            rejectOrder.setDate(date);
            rejectRepo.save(rejectOrder);

            transactionRepo.delete(transaction);




            return "Order " + poNumber + " has been REJECTED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }




    }


    public void rejectReason(int poNumber, String reason) {
        //Add order details to rejectOrders
        RejectOrders rejectOrder = rejectRepo.findById(poNumber).get();

        rejectOrder.setReason(reason);

    }



    public String generateAIRejectionReason(int poNumber) {

        //find the order by poNumber
        List<Transactions> transactions = transactionRepo.findByPurchaseOrder_PoNumber(poNumber);
        if (transactions.isEmpty()) {
            return "Order " + poNumber + " not found";
        }

        Transactions transaction = transactions.get(0);
        Orders order = transaction.getPurchaseOrder();
        if (order == null) {
            return "PurchaseOrder not linked to ConfirmOrder";
        }

        Stocks stock = stockRepo.findById(order.getItemCode()).get();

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
                order.getItemName(),
                order.getItemCode(),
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











}