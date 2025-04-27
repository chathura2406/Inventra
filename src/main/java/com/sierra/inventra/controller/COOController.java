package com.sierra.inventra.controller;



import com.sierra.inventra.dto.OrderDto;
import com.sierra.inventra.service.COOService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")

public class COOController {

    @Autowired
    private COOService cooService;

    @GetMapping("/ChiefOperatingOfficer")
    public RedirectView serverHomePage() {
        return new RedirectView("/COOHome.html");
    }

    @GetMapping("/getValidatedOrders")
    public List<OrderDto> getValidatedOrders() {
        return cooService.getValidatedOrders();
    }

    @PutMapping("/{poNumber}/approve")
    public String acceptOrder(@PathVariable int poNumber) {
        return cooService.confirmOrder(poNumber);
    }

    @PutMapping("/{poNumber}/rejectByCoo")
    public String rejectOrder(@PathVariable int poNumber) {
        return cooService.rejectOrder(poNumber);
    }
}