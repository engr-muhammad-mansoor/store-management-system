package com.example.ams.data.products_data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductItemHistoryController {

    @Autowired
    private ProductItemHistoryService productItemHistoryService;

    @GetMapping("/employee/product-item-history/{historyId}")
    public ResponseEntity<?> getProductItemHistoryById(@PathVariable Long historyId) {
        try {
            ProductItemHistoryDTO productItemHistory = productItemHistoryService.getProductItemHistoryById(historyId);
            return new ResponseEntity<>(productItemHistory, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product item history", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/product-item-history/product/{productItemId}")
    public ResponseEntity<?> getProductItemHistoryByProductItemId(@PathVariable Long productItemId) {
        try {
            List<ProductItemHistoryDTO> historyList = productItemHistoryService.getProductItemHistoryByProductItemId(productItemId);
            return new ResponseEntity<>(historyList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/employee/product-item-history/add")
    public ResponseEntity<?> createProductItemHistory(@RequestBody ProductItemHistoryDTO historyDTO) {
        try {
            ProductItemHistoryDTO createdHistory = productItemHistoryService.createProductItemHistory(historyDTO);
            return new ResponseEntity<>(createdHistory, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to create product item history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/employee/product-item-history/{historyId}")
    public ResponseEntity<?> updateProductItemHistory(@PathVariable Long historyId, @RequestBody ProductItemHistoryDTO historyDTO) {
        try {
            ProductItemHistoryDTO updatedHistory = productItemHistoryService.updateProductItemHistory(historyId, historyDTO);
            return new ResponseEntity<>(updatedHistory, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product item history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/employee/product-item-history/{historyId}")
    public ResponseEntity<?> deleteProductItemHistory(@PathVariable Long historyId) {
        try {
            productItemHistoryService.deleteProductItemHistory(historyId);
            return new ResponseEntity<>("Record deleted successfully", HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete product item history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
