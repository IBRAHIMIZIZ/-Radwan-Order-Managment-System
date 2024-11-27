package com.market.acm.Model.Mapper;

import com.market.acm.Model.DTO.UserDto.ManagerReqDTO;
import com.market.acm.Model.Entities.Market_Manager;

public class ManagerReqToManager {
    public Market_Manager reqToAdmin(ManagerReqDTO managerReqDTO) {
        Market_Manager manager = new Market_Manager();
        manager.setMarket_id(managerReqDTO.getMarket_id());
        manager.setEmp_id(managerReqDTO.getEmployeeId());
        manager.setPincode(managerReqDTO.getPincode());
        return manager;
    }

}
