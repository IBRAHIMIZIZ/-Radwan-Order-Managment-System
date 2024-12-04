package com.market.acm.Service;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.DTO.UserDto.LoginDto;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Mapper.EmployeeReqToEmployee;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Model.Repository.EmployeeRepository;
import com.market.acm.Utilities.Hashing;
import com.market.acm.Utilities.PasswordGenerator;
import com.market.acm.Valdtion.Errors.SqlErrors;
import com.market.acm.Valdtion.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.*;

@Service
public class EmployeeService {

    @Autowired
    private SqlErrors sqlError = new SqlErrors();

    @Autowired
    private Result result = new Result();

    public Object saveEmployee(EmployeeReqDTO employeeReqDTO) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        EmployeeReqToEmployee employeeReqToEmp = new EmployeeReqToEmployee();
        Employee employee = employeeReqToEmp.DtoReqToUser(employeeReqDTO);
        String password = PasswordGenerator.generatePassword();
        String email = employeeReqDTO.getName() + "@acm.system.jo" ;
        employee.setPassword(password);
        employee.setEmail(email);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.insertEmployee, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, employeeReqDTO.getName());
            preparedStatement.setString(2, "2003-03-07");
            preparedStatement.setString(3, employee.getEmail());
            preparedStatement.setString(4, Hashing.hashPassword(password));
            preparedStatement.setString(5, employeeReqDTO.getRole());
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                employee.setEmployee_id(resultSet.getInt(1));
            }
            connection.commit();
        } catch (SQLException exception) {
            ConnectionClass.rollbackConnection(connection);
            System.out.println(exception.getMessage());
            return this.result.saveUserResponse(employee.getEmail());
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return employee;
    }

    public Object deleteEmployee(Integer employee_id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.deleteEmployeeById);
            preparedStatement.setInt(1, employee_id);
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return null;
    }

    public Object getEmployee(Integer employee_id) {
        Employee employee = new Employee();
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = connection.prepareStatement(EmployeeRepository.getEmployeeById);
            preparedStatement.setInt(1, employee_id);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                employee.setEmployee_id(resultSet.getInt(1));
                employee.setName(resultSet.getString(2));
                employee.setEmail(resultSet.getString(3));
            }
        } catch (SQLException e) {
            ConnectionClass.rollbackConnection(connection);
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }

        return employee;
    }

    public Object empLogin(LoginDto loginDto) {
        Connection connection = ConnectionClass.getConnection();
        EmpLoginResponse response = new EmpLoginResponse();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        loginDto.setPassword(Hashing.hashPassword(loginDto.getPassword()));
        try {
            preparedStatement = connection.prepareStatement(EmployeeRepository.logIn);
            preparedStatement.setString(1, loginDto.getEmail());
            preparedStatement.setString(2, loginDto.getPassword());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                response.setEmployee_id(resultSet.getInt("employee_id"));
                response.setEmployee_name(resultSet.getString("name"));
                response.setEmail(resultSet.getString("email"));
                response.setRole(resultSet.getString("role"));
                if (response.getRole().equals("admin"))
                    return new AdminService().adminLogin(response, connection);
                else if (response.getRole().equals("manager"))
                    return new ManagerService().mangerLogin(response, connection);
                else
                    return new Result().getLoginResponse(response);

            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return new SqlErrors().createDataErrors(e.getErrorCode(), loginDto.getEmail());
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return this.result.getLoginResponse(new Object());
    }

    public static void main(String[] args) {
        EmployeeService employeeService = new EmployeeService();
        EmployeeReqDTO e = new EmployeeReqDTO();
        e.setRole("employee");
        e.setName("Ib");
        System.out.println(employeeService.saveEmployee(e));

    }


}
