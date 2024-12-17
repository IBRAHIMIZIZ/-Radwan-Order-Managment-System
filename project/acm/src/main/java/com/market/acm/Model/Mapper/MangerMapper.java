package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.DTO.UserDto.ManagerReqDTO;
import com.market.acm.Model.Entities.Market_Manager;

public class MangerMapper {
    public Market_Manager reqToAdmin(ManagerReqDTO managerReqDTO) {
        Market_Manager manager = new Market_Manager();
        manager.setMarket_id(managerReqDTO.getMarket_id());
        manager.setEmployee_id(managerReqDTO.getEmployeeId());
        return manager;
    }
    public Market_Manager loginResponseToManager(EmpLoginResponse empLoginResponse) {
        Market_Manager manager = new Market_Manager();
        manager.setEmployee_id(empLoginResponse.getEmployee_id());
        manager.setEmail(empLoginResponse.getEmail());
        manager.setEmployee_name(empLoginResponse.getEmployee_name());
        manager.setRole(empLoginResponse.getRole());
        manager.setBirthday(empLoginResponse.getBirthday());
        return manager;
    }

}
