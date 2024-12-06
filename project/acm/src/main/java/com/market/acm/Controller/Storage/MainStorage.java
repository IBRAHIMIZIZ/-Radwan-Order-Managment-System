package com.market.acm.Controller.Storage;

import com.market.acm.Model.Entities.Main_Storage;
import com.market.acm.Service.MainStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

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
}
