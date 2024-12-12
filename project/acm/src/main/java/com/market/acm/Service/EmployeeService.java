package com.market.acm.Service;

import com.market.acm.Model.DTO.UserDto.EmployeeReqDTO;
import com.market.acm.Model.DTO.UserDto.forgetpassword;
import com.market.acm.Model.DTO.UserDto.LoginDto;
import com.market.acm.Model.DTO.UserDto.EmpLoginResponse;
import com.market.acm.Model.Entities.Employee;
import com.market.acm.Model.Entities.Salary;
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
import java.time.LocalDate;
import java.util.ArrayList;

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
        LocalDate currentDate = LocalDate.now();
        String email = currentDate.toString().replace("-", "");
        EmployeeReqToEmployee employeeReqToEmp = new EmployeeReqToEmployee();
        Employee employee = employeeReqToEmp.DtoReqToUser(employeeReqDTO);
        String password = PasswordGenerator.generatePassword();
        employee.setPassword(password);
        employee.setEmail(email);
        Object status = new Object();
        salaryService salaryService = new salaryService();
        Salary salary = new Salary();
        salary.setTotalSalary(employeeReqDTO.getSalary());
        salary.setSalary(employeeReqDTO.getSalary());
        employee.setSalary(salary);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.insertEmployee, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, employeeReqDTO.getEmployee_name());
            preparedStatement.setString(2, employeeReqDTO.getBirthday());
            preparedStatement.setString(3, "");
            preparedStatement.setString(4, Hashing.hashPassword(password));
            preparedStatement.setString(5, employeeReqDTO.getRole());
            preparedStatement.executeUpdate();
            System.out.println(employee.getBirthday());
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                employee.setEmployee_id(resultSet.getInt(1));
                email = employee.getEmail() + resultSet.getInt(1) + "@phu.acm.org";
                employee.setEmail(email);
                status = setEmail(connection, employee);
                if (status instanceof Employee) {
                    status = salaryService.initializingSalary(employee, connection);
                    connection.commit();
                }
                connection.commit();
                return status;
            }

        } catch (SQLException exception) {
            ConnectionClass.rollbackConnection(connection);
            System.out.println(exception.getMessage());
            return this.result.saveUserResponse(employee.getEmail());
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
        return this.result.result(employee);
    }

    public Object setEmail(Connection connection, Employee employee) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement("update employee set email=? where employee_id = ?");
            preparedStatement.setString(1, employee.getEmail());
            preparedStatement.setInt(2, employee.getEmployee_id());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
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

    public Object forgetPassword(forgetpassword data) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        String password = PasswordGenerator.generatePassword();
        data.setNewPassword(password);
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement("update employee set password=? where email = ? and birthday = ? ");
            preparedStatement.setString(1, Hashing.hashPassword(password));
            preparedStatement.setString(2, data.getEmail());
            preparedStatement.setString(3, data.getBirthday());
            int status = preparedStatement.executeUpdate();
            connection.commit();
            if (status == 0)
                return this.sqlError.createDataErrors(new SQLException().getErrorCode(), data.getBirthday() + " or " + data.getEmail() + " not found ");
            else
                return data;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return this.sqlError.createDataErrors(e.getErrorCode(), data.getBirthday() + " or " + data.getEmail() + " not found ");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }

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
                employee.setEmployee_name(resultSet.getString(2));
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
                response.setBirthday(resultSet.getString("birthday"));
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

    public Object getAllEmployee() {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Employee> allEmployees = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.getAllEmployees);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allEmployees.add(new Employee(
                        resultSet.getInt("employee_id"),
                        resultSet.getString("name"),
                        resultSet.getString("birthday"),
                        resultSet.getString("email"),
                        resultSet.getString("role")));
            }
            connection.commit();
            return allEmployees;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public Object getAllEmployeesByMarket(String marketName) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Employee> allEmployees = new ArrayList<>();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement(EmployeeRepository.getAllEmployeesByMarket);
            preparedStatement.setString(1, marketName);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                allEmployees.add(new Employee(
                        resultSet.getInt("employee_id"),
                        resultSet.getString("name"),
                        resultSet.getString("birthday"),
                        resultSet.getString("email"),
                        resultSet.getString("role")));
            }
            connection.commit();
            return allEmployees;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlError.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement, resultSet);
        }
    }

    public static void main(String[] args) {
//        EmployeeService employeeService = new EmployeeService();
//        EmployeeReqDTO employeeReqDTO = new EmployeeReqDTO();
//        employeeReqDTO.setRole("admin");
//        employeeReqDTO.setBirthday(LocalDate.now().toString());
//        employeeReqDTO.setEmployee_name("ibraheem tayem");
//        employeeReqDTO.setSalary(280);
//        System.out.println(employeeService.saveEmployee(employeeReqDTO)); //2024120598@phu.acm.org ACM@re$pONdCHARger!N
        EmployeeService employeeService = new EmployeeService();
        ArrayList<Employee> employees = (ArrayList<Employee>) employeeService.getAllEmployeesByMarket("cyka");
        for (Employee employee : employees) {
            System.out.println(employee.toString());
        }
    }


}
