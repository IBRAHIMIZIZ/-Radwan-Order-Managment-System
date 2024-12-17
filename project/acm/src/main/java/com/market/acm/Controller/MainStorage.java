package com.market.acm.Controller;

import com.market.acm.Model.DTO.StorageDTO.UpdatePriceDto;
import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Service.MainStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/main-storage")
@RestController
@CrossOrigin
public class MainStorage {
    @Autowired
    private MainStorageService mainStorage = new MainStorageService();

    @GetMapping(path = "/get-all-products")
    public Object getAllProducts() {
        return this.mainStorage.getAllMainStorageProducts();
    }

    @GetMapping(path = "/restock")
    public Object restock(@RequestParam int productId, @RequestParam int quantity) {
        return this.mainStorage.restock(productId, quantity);
    }

    @GetMapping(path = "/delete")
    public Object restock(@RequestParam int productId) {
        return this.mainStorage.deleteProduct(productId);
    }

    @PostMapping(path = "/add-product")
    public Object addProduct(@RequestBody Main_Storage product) {
        return this.mainStorage.addNewProduct(product);
    }

    @PostMapping(path = "/update")
    public Object updateProduct(@RequestBody Main_Storage product) {
        return this.mainStorage.updateProductInformation(product);
    }

    @PostMapping(path = "/update-price")
    public Object updatePrice(@RequestParam int productId , @RequestParam float newPrice) {
        return this.mainStorage.updatePrice(new UpdatePriceDto(productId, newPrice));
    }
}
