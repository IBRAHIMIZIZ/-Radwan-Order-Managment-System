package com.market.acm.Utilities;

import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class DataAndTime {

    @Autowired
    private static SqlErrors sqlErrors;

    private static final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

    public static Object getDate(Date date) {
        if (date != null) {
            return formatter.format(date);
        } else {
            return sqlErrors.createDataErrors(1045, "birthday");
        }
    }
}
