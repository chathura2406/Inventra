package com.sierra.inventra.controller;

import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.service.FMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@CrossOrigin("http://localhost:3000")
@RequestMapping(value = "api/v1")

public class FMController {

    @Autowired
    private FMService fmService;


    @GetMapping("/getConfirmedOrders")
    public Object getConfirmOrders(){
        return fmService.getConfirmOrders();
    }

    @PutMapping("/{poNumber}/settle/{txId}")
    public String settleOrder(@PathVariable int poNumber, @PathVariable int txId,  @RequestParam LocalDate date) {
        return fmService.settleOrder(poNumber, txId, date);
    }

    @PutMapping("/{poNumber}/rejectByFm")
    public String rejectOrder(@PathVariable int poNumber, @RequestParam LocalDate date) {
        return fmService.rejectOrder(poNumber, date);
    }

    @GetMapping("/getSettledOrdersHistory")
    public List<TransactionsDto> getSettledOrders(){
        return fmService.getTransactions();
    }
}
