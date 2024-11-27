package com.market.acm;

import com.market.acm.Utilities.ConnectionClass;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AcmApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcmApplication.class, args);
        ConnectionClass.getConnection();
    }


}


