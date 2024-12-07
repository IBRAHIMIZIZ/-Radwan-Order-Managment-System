package com.market.acm.Service;

import com.market.acm.Model.DTO.SalesDto.SalesReq;
import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Entities.Salary;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Service
public class salaryService {

    @Autowired
    private SqlErrors sqlErrors = new SqlErrors();

    @Autowired
    private Result result = new Result();

    public Object initializingSalary(Employee employee, Connection connection) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement("insert into salary values(?,?,0,0,?)");
            preparedStatement.setInt(1, employee.getEmployee_id());
            preparedStatement.setFloat(2, employee.getSalary().getSalary());
            preparedStatement.setFloat(3, employee.getSalary().getSalary());
            employee.getSalary().setTotalSalary(employee.getSalary().getSalary());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }
        return this.result.result(employee);
    }

    public Object addBonus(int id, float bonus) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement("UPDATE salary SET bonus = bonus + ?, total = total + ? WHERE employee_id = ?");
            preparedStatement.setFloat(1, bonus);
            preparedStatement.setFloat(2, bonus);
            preparedStatement.setInt(3, id);
            int status = preparedStatement.executeUpdate();
            connection.commit();
            if (status == 1)
                return bonus;
            else
                return this.sqlErrors.createDataErrors(1,"");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }

    }

    public Object setDeduction(int id, float deduction) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement("update salary set deduction = deduction + ? , total = total - ?  where employee_id = ?");
            preparedStatement.setFloat(1, deduction);
            preparedStatement.setFloat(2, deduction);
            preparedStatement.setInt(3, id);
            int status = preparedStatement.executeUpdate();
            connection.commit();
            if (status == 1)
                return deduction;
            else
                return this.sqlErrors.createDataErrors(1,"");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
    }

    public Object updateSalary(int id, float salary) {
        PreparedStatement preparedStatement = null;
        Connection connection = ConnectionClass.getConnection();
        try {
            preparedStatement = connection.prepareStatement("update salary set salary =  ? , total = salary - total where employee_id = ?");
            preparedStatement.setFloat(1, salary);
            preparedStatement.setFloat(2, id);
            if (preparedStatement.executeUpdate() == 1)
                return salary;
            else
                return this.sqlErrors.createDataErrors(1,"");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
    }

    public static void main(String[] args) {
        salaryService salaryService = new salaryService();
        System.out.println(salaryService.updateSalary(83, 1000));
        MarketService marketService = new MarketService();
        SalesReq salesReq = new SalesReq();
        salesReq.setMarketId(74);
        salesReq.setProductName("s24");
        salesReq.setQuantity(5);
        System.out.println(marketService.sell(salesReq)); // 15  7.57
    }


}
