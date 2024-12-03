package com.market.acm.Model.Repository;

public class AdminRepository {
    public static final String insertAdmin = "insert into admin values(?,?,?)";
    public static final String adminLogin = "select * from admin where admin_id = ? ";
}
