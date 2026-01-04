package com.example.ams.data.products_data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductItemService productItemService;

    @GetMapping("/employee/product/all")
    public ResponseEntity<?> getAllProducts() {
        try {
            List<ProductDTO> products = productService.getAllProducts();
            return new ResponseEntity<>(products, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve products: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/employee/product/{productId}")
    public ResponseEntity<?> getProductById(@PathVariable(name = "productId") Long productId) {
        try {
            ProductDTO product = productService.getProductById(productId);
            return new ResponseEntity<>(product, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/employee/product/material/{material}")
    public ResponseEntity<?> getProductByMaterial(@PathVariable String material) {
        try {
            List<ProductDTO> product = productService.getProductByMaterial(material);
            return new ResponseEntity<>(product, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/employee/product/description/{description}")
    public ResponseEntity<?> getProductByDescription(@PathVariable String description) {
        try {
            List<ProductDTO> product = productService.getProductByDescription(description);
            return new ResponseEntity<>(product, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("No Record found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to retrieve product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/employee/product/add-product")
    public ResponseEntity<?> createProduct(@RequestBody ProductDTO productDTO) {
        try {
            ProductDTO createdProduct = productService.createProduct(productDTO);
            return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Product with specifications already exists");
        } catch (Exception e) {
            return  ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e);
        }
    }

    @PutMapping("/employee/product/update/{productId}")
    public ResponseEntity<?> updateProduct(@PathVariable Long productId, @RequestBody ProductDTO productDTO) {
        try {
            ProductDTO updatedProduct = productService.updateProduct(productId, productDTO);
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Product with description " + productDTO.getDescription() + " already exists", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/employee/product/delete/{productId}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long productId) {
        try {
            productService.deleteProduct(productId);
            return new ResponseEntity<>("Record successfully deleted", HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete product: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


//    @PutMapping("/employee/product/update-daily-price")
//    public ResponseEntity<?> updateDailyPricePerGram(@RequestParam double newPrice, @RequestBody ProductDTO productDTO) {
//        try {
//            productService.updateDailyPrice(productDTO, newPrice);
//            return new ResponseEntity<>("Price updated successfully", HttpStatus.OK);
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>("Product with id: " + productDTO.getId(), HttpStatus.BAD_REQUEST);
//        } catch (Exception e) {
//            return new ResponseEntity<>("Failed to update product: " + e.getMessage(), HttpStatus.NOT_FOUND);
//        }
//    }


    @GetMapping("/employee/filter")
    public List<ProductDTO> filterProducts(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String material) throws Exception {
        try {
            return productService.filterProducts(brand, model, category, type, description, material);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e);
        }
    }
}