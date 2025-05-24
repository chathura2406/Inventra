package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.Stocks;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.repo.StockRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SKService {

    @Autowired
    private StockRepo stockRepo;

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private ModelMapper modelMapper;


    public List<PurchaseOrderDto> getSettledOrders() {
        List<PurchaseOrders> settledOrders = purchaseOrderRepo.findByStatus("SETTLED");
        return modelMapper.map(settledOrders, new TypeToken<List<PurchaseOrderDto>>() {
        }.getType());
    }

    public List<StockDto> getStocks() {
        List<Stocks> stocks = stockRepo.findAll();
        return modelMapper.map(stocks, new TypeToken<List<StockDto>>() {
        }.getType());
    }

    public StockDto updateStocks(StockDto stockDto) {
        stockRepo.save(modelMapper.map(stockDto, Stocks.class));
        return stockDto;
    }

    public StockDto addItem(StockDto stockDto) {
        stockRepo.save(modelMapper.map(stockDto, Stocks.class));
        return stockDto;
    }

    @Transactional
    public String finalizeOrder(int poNumber) {
        Optional<PurchaseOrders> optionalOrder = purchaseOrderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            PurchaseOrders order = optionalOrder.get();
            order.setStatus("FINALIZED"); // Set status to "FINALIZED"
            purchaseOrderRepo.save(order); // Save the updated order


            //Update stocks automatically after finalizing....
            Stocks stock = stockRepo.findById(Integer.valueOf(order.getItemCode().getItemCode())).get();
            stock.setInStock(stock.getInStock() + order.getQuantity());
            stockRepo.save(stock);


            return "Order " + poNumber + " has been FINALIZED.";



        } else {
            return "Order not found!";
        }

    }

    public String rejectOrder(int poNumber) {

        PurchaseOrders order = purchaseOrderRepo.findById(poNumber).get();
        order.setStatus("REJECTED"); // Set status to "REJECTED"
        purchaseOrderRepo.save(order); // Save the updated order
        return "Order " + poNumber + " has been REJECTED.";
    }



}
