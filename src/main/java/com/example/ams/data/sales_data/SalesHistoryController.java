package com.example.ams.data.sales_data;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SalesHistoryController {

    @Autowired
    private SalesHistoryService salesHistoryService;

    @GetMapping("/employee/s-h/all")
    public ResponseEntity<?> getAllSalesHistory() {
        try {
            List<SalesHistoryDTO> salesHistoryList = salesHistoryService.getAllSalesHistory();
            return new ResponseEntity<>(salesHistoryList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("No Record found" , HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/employee/s-h/{salesHistoryId}")
    public ResponseEntity<?> getSalesHistoryById(@PathVariable long salesHistoryId) {
        try {
            SalesHistoryDTO salesHistory = salesHistoryService.getSalesHistoryById(salesHistoryId);
            if (salesHistory != null) {
                return new ResponseEntity<>(salesHistory, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("No record found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving sales history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/s-h/product/{productId}")
    public ResponseEntity<?> getSalesHistoryByProductId(@PathVariable long productId) {
        try {
            List<SalesHistoryDTO> salesHistory = salesHistoryService.getSalesHistoryByProductId(productId);
            if (!salesHistory.isEmpty()) {
                return new ResponseEntity<>(salesHistory, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving sales history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/employee/s-h/add")
    public ResponseEntity<?> createSalesHistory(@RequestBody SalesHistoryDTO salesHistoryDTO) {
        try {
            SalesHistoryDTO createdSalesHistory = salesHistoryService.createSalesHistory(salesHistoryDTO);
            return new ResponseEntity<>(createdSalesHistory, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Record already exists", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Error creating sales history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/employee/s-h/{salesHistoryId}")
    public ResponseEntity<?> updateSalesHistory(@PathVariable long salesHistoryId, @RequestBody SalesHistoryDTO salesHistoryDTO) {
        try {
            SalesHistoryDTO updatedSalesHistory = salesHistoryService.updateSalesHistory(salesHistoryId, salesHistoryDTO);
            if (updatedSalesHistory != null) {
                return new ResponseEntity<>(updatedSalesHistory, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("No Record found against " + salesHistoryId, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating sales history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/employee/s-h/{salesHistoryId}")
    public ResponseEntity<?> deleteSalesHistory(@PathVariable long salesHistoryId) {
        try {
            salesHistoryService.deleteSalesHistory(salesHistoryId);
            return new ResponseEntity<>("Successfully deleted" , HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Error deleting sales history: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/employee/s-h/item/{itemCode}")
    public ResponseEntity<?> getSalesHistoryByItemCode(@PathVariable long itemCode) {
        try {
            List<SalesHistoryDTO> salesHistory = salesHistoryService.getSalesHistoryByItemCode(itemCode);
            if (!salesHistory.isEmpty()) {
                return new ResponseEntity<>(salesHistory, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving sales history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
