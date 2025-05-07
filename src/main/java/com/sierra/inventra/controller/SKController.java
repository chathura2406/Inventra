package com.sierra.inventra.controller;


import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.service.SKService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@RestController
@CrossOrigin("http://localhost:3000")

@RequestMapping(value = "api/v1")
public class SKController {

    @Autowired
    private SKService skService;

    @GetMapping("/getSettledOrders")
    public List<TransactionsDto> getSettledOrders(){
        return skService.getSettledOrders();
    }


    @GetMapping("/getStocks")
    public List<StockDto> getStocks(){
        return skService.getStocks();
    }


    @PostMapping("/addItem")
    public StockDto AddNewItem(@RequestBody StockDto stockDto){
        return skService.addItem(stockDto);
    }

    @PutMapping("/{poNumber}/finalize")
    public String finalizeOrder(
            @PathVariable int poNumber,
            @RequestBody Map<String, String> requestBody) {

        LocalDate date = LocalDate.parse(requestBody.get("date"));
        return skService.finalizeOrder(poNumber, date);
    }

    @PutMapping("/{poNumber}/rejectBySk")
    public String rejectOrder(@PathVariable int poNumber, @RequestParam String rejectReason) {
        String result = skService.rejectOrder(poNumber); // Call this first
        skService.rejectReason(poNumber, rejectReason);  // Then this
        return result;
    }

    @GetMapping("/{poNumber}/generateAIReason")
    public String generateAIReason(@PathVariable int poNumber) {
        return skService.generateAIRejectionReason(poNumber);
    }





}

