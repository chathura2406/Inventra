package com.sierra.inventra.controller;


import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.service.SMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")

public class SMController {

    @Autowired
    private SMService smService;

    @GetMapping("/SalesManager")
    public RedirectView serverHomePage() {
        return new RedirectView("/SMHome.html");
    }

    @GetMapping("/getPendingOrders")
    public List<PurchaseOrderDto> getPendingOrders(){
        return smService.getPendingOrders();
    }

    @PutMapping("/{poNumber}/accept")
    public String acceptOrder(@PathVariable int poNumber) {
        return smService.acceptOrder(poNumber);
    }

    @PutMapping("/{poNumber}/reject")
    public String rejectOrder(@PathVariable int poNumber) {
        return smService.rejectOrder(poNumber);
    }
}
