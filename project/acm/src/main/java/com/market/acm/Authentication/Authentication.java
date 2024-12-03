package com.market.acm.Authentication;

import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

@Service
public class Authentication {

    public ResponseEntity<EmpLoginResponse> AdminDashboard(EmpLoginResponse response) {
        String role = "admin";
        System.out.println(response.getRole());
        if (role.equals(response.getRole()))
            return ResponseEntity.ok().body(response);
        else
            return ResponseEntity.notFound().build();
    }


    public Object adminDashboard(EmpLoginResponse response) {

        System.out.println(response.getRole());
        if ("admin".equals(response.getRole())) {
            return new ModelAndView("redirect:../admin/dashboard"); // Redirect to Admin Dashboard
        } else {
            return new ModelAndView("redirect:/404"); // Redirect to Error page
        }
    }



}
