package com.market.acm.Controller.StorageController;

import com.market.acm.Service.MainStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping(path = "/main-storage")
public class MainStorageController {

    @Autowired
    private MainStorageService mainStorageService;

    @GetMapping(path = "/get-all-products")
    public Object getAllProduct(){
        return this.mainStorageService.getAllMainStorageProducts();
    }

}
