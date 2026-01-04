// DailyPriceHistoryController.java
package com.example.ams.data.daily_price;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DailyPriceHistoryController {

    @Autowired
    private DailyPriceHistoryService dailyPriceHistoryService;

    @GetMapping("/employee/get-all-daily-price-history")
    public ResponseEntity<?> getAllDailyPriceHistory() {
        try {
            List<DailyPriceHistoryDTO> historyList = dailyPriceHistoryService.getAllDailyPriceHistory();
            return new ResponseEntity<>(historyList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/get-dph/{id}")
    public ResponseEntity<?> getDailyPriceHistoryById(@PathVariable Long id) {
        try {
            DailyPriceHistoryDTO historyDTO = dailyPriceHistoryService.getDailyPriceHistoryById(id);
            if (historyDTO != null) {
                return new ResponseEntity<>(historyDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/get-dph-by-product/{productItemId}")
    public ResponseEntity<?> getDailyPriceHistoryByProductItemId(@PathVariable Long productItemId) {
        try {
            List<DailyPriceHistoryDTO> historyList = dailyPriceHistoryService.getDailyPriceHistoryByProductItemId(productItemId);
            return new ResponseEntity<>(historyList, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("No record found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Server Error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping("/employee/employee/add/dph")
    public ResponseEntity<?> createDailyPriceHistory(@RequestBody DailyPriceHistoryDTO historyDTO) {
        try {
            DailyPriceHistoryDTO createdHistory = dailyPriceHistoryService.createDailyPriceHistory(historyDTO);
            return new ResponseEntity<>(createdHistory, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Server Error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/employee/update-dph/{id}")
    public ResponseEntity<?> updateDailyPriceHistory(@PathVariable Long id, @RequestBody DailyPriceHistoryDTO historyDTO) {
        try {
            DailyPriceHistoryDTO updatedHistory = dailyPriceHistoryService.updateDailyPriceHistory(id, historyDTO);
            if (updatedHistory != null) {
                return new ResponseEntity<>(updatedHistory, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("No record found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Server Error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/employee/delete-dph/{id}")
    public ResponseEntity<?> deleteDailyPriceHistory(@PathVariable Long id) {
        try {
            dailyPriceHistoryService.deleteDailyPriceHistory(id);
            return new ResponseEntity<>("Successfully deleted", HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("No record found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/daily-price-history/export-excel")
    public ResponseEntity<byte[]> exportDailyPriceHistoryToExcel(@RequestParam long productId, @RequestParam int purity) {
        try {
            List<DailyPriceHistoryDTO> historyList = dailyPriceHistoryService.getDailyPriceHistoryByProductIdAndPurity(productId, purity);
            byte[] excelContent = dailyPriceHistoryService.exportDailyPriceHistoryToExcel(historyList);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "daily_price_history.xlsx");

            return new ResponseEntity<>(excelContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
