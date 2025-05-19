package com.sierra.inventra.controller;


import com.sierra.inventra.dto.InventoryDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.service.SKService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
    public Object getSettledOrders(){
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

    @PutMapping("/updateItem/{itemCode}")
    public StockDto UpdateItem(@RequestBody StockDto stockDto, @PathVariable int itemCode){
        return skService.updateStocks (stockDto, itemCode);
    }

    @DeleteMapping("/deleteItem/{itemCode}")
    public ResponseEntity<String> deleteItem(@PathVariable int itemCode) {
        skService.deleteStock(itemCode);
        return ResponseEntity.ok("Item deleted successfully.");
    }


    @PutMapping("/{poNumber}/finalize")
    public String finalizeOrder(@PathVariable int poNumber, @RequestBody Map<String, String> requestBody) {

        LocalDate date = LocalDate.parse(requestBody.get("date"));
        return skService.finalizeOrder(poNumber, date);
    }

    @PutMapping("/{poNumber}/rejectBySk")
    public String rejectOrder(@PathVariable int poNumber, @RequestParam String rejectReason, @RequestBody Map<String, String> requestBody) {

        LocalDate date = LocalDate.parse(requestBody.get("date"));
        String result = skService.rejectOrder(poNumber, date); // Call this first
        skService.rejectReason(poNumber, rejectReason);  // Then this
        return result;
    }

    @GetMapping("/{poNumber}/generateAIReason")
    public String generateAIReason(@PathVariable int poNumber) {
        return skService.generateAIRejectionReason(poNumber);
    }

    @GetMapping("/{poNumber}/downloadGRN")
    public ResponseEntity<byte[]> downloadGRN(@PathVariable int poNumber) {
        byte[] pdf = skService.generatePdf(poNumber);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "GRN_" + poNumber + ".pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/getFinalizedOrdersHistory")
    public List<InventoryDto> getFinalizedOrders(){
        return skService.getInventory();
    }













}

