package com.example.ams.data.products_data;

import com.example.ams.user.UserNotFoundException;
import com.example.ams.user.UserProductItemReturnDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductItemController {

    @Autowired
    private ProductItemService productItemService;


    @GetMapping("/employee/product-items/all")
    public ResponseEntity<?> getAllProductItems() {
        try {
            List<ProductItemDTO> products = productItemService.getAllProductItems();
            return new ResponseEntity<>(products, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/employee/product-items/{itemId}")
    public ResponseEntity<?> getProductItemById(@PathVariable Long itemId) {
        try {
            ProductItemDTO productItem = productItemService.getProductItemById(itemId);
            if (productItem != null) {
                return new ResponseEntity<>(productItem, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Product item not found for ID: " + itemId, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product item: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/product-item/purity")
    public ResponseEntity<?> getProductItemByProductIdAndPurity(
            @RequestParam Long productId,
            @RequestParam int purity
    ) {
        try {
            List<ProductItemDTO> productItems = productItemService.getProductItemByProductIdAndPurity(productId, purity);
            return ResponseEntity.ok(productItems);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product items: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/product-item/weight")
    public ResponseEntity<?> getProductItemByProductIdAndWeight(
            @RequestParam Long productId,
            @RequestParam double weight
    ) {
        try {
            List<ProductItemDTO> productItems = productItemService.getProductItemByProductIdAndWeight(productId, weight);
            return ResponseEntity.ok(productItems);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product items: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping("/employee/product-item/add-product-item")
    public ResponseEntity<?> createProductItem(@RequestBody ProductItemDTO productItemDTO) {
        try {
            ProductItemDTO createdProductItem = productItemService.createProductItem(productItemDTO);
            return new ResponseEntity<>(createdProductItem, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to create product item: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/employee/product-item/{itemId}")
    public ResponseEntity<?> updateProductItem(@PathVariable Long itemId, @RequestBody ProductItemDTO productItemDTO) {
        try {
            ProductItemDTO updatedProductItem = productItemService.updateProductItem(itemId, productItemDTO);
            if (updatedProductItem != null) {
                return new ResponseEntity<>(updatedProductItem, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Product item not found for ID: " + itemId, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product item: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/employee/product-item/{itemId}")
    public ResponseEntity<?> deleteProductItem(@PathVariable Long itemId) {
        try {
            productItemService.deleteProductItem(itemId);
            return new ResponseEntity<>("Record deleted successfully", HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete product item: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/employee/product-item/update-daily-price")
    public ResponseEntity<?> updateDailyPricePerGram(@RequestParam double newPrice, @RequestBody ProductItemDTO productDTO) {
        try {
            productItemService.updateDailyPrice(productDTO, newPrice);
            return new ResponseEntity<>("Price updated successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Product with id: " + productDTO.getItemId(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/employee/product-item/purity/count")
    public ResponseEntity<?> getProductItemCountByProductIdAndPurity(
            @RequestParam Long productId,
            @RequestParam int purity
    ) {
        try {
            List<ProductItemDTO> productItems = productItemService.getProductItemByProductIdAndPurity(productId, purity);
            long size = productItems.size();
            return ResponseEntity.ok(size);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product items: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/product-item/weight/count")
    public ResponseEntity<?> getProductItemCountByProductIdAndWeight(
            @RequestParam Long productId,
            @RequestParam double weight
    ) {
        try {
            List<ProductItemDTO> productItems = productItemService.getProductItemByProductIdAndWeight(productId, weight);
            long size = productItems.size();

            return ResponseEntity.ok(size);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product items: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/admin/product-item/update-max-discount")
    public ResponseEntity<?> updateMaxDiscountPerItem(@RequestParam int newValue, @RequestBody ProductItemDTO productDTO) {
        try {
            productItemService.updateMaxDiscount(productDTO, newValue);
            return new ResponseEntity<>("Value updated successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Product with id: " + productDTO.getItemId(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/employee/product-item/assign-to-seller")
    public ResponseEntity<?> assignProductToSeller(@RequestBody UserProductItemLinkDTO linkDTO) {
        try {
            productItemService.assignProductToSeller(linkDTO);
            return new ResponseEntity<>("Item assigned to seller successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Product with id: " + linkDTO.getProductId() + " not found", HttpStatus.BAD_REQUEST);
        }
        catch (UserNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
        }
        catch (Exception e) {
            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/employee/product-item/return-to-manager")
    public ResponseEntity<?> returnProductToManager(@RequestBody UserProductItemReturnDTO returnDTO) {
        try {
            productItemService.returnProductsToManager(returnDTO);
            return new ResponseEntity<>("Returned to manager successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Product with id: " + returnDTO.getProductId() + " not found", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

}
