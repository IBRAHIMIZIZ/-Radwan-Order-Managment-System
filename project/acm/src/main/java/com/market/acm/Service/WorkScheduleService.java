package com.market.acm.Service;

import com.market.acm.Model.Entities.WorkSchedule;
import com.market.acm.Model.Entities.work_schedule_employee;
import com.market.acm.Utilities.ConnectionClass;
import com.market.acm.Valdtion.Errors.SqlErrors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;

@Service
public class WorkScheduleService {
    @Autowired
    SqlErrors sqlErrors = new SqlErrors();

    public Object saveEmployeeSchedule(WorkSchedule workSchedule, int employee_id) {
        Connection connection = ConnectionClass.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        work_schedule_employee Schedule_employee = new work_schedule_employee();
        try {
            connection.setAutoCommit(false);
            preparedStatement = connection.prepareStatement("insert into work_schedule values(null,?,?,?)", Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, workSchedule.getMarket_id());
            preparedStatement.setString(2, workSchedule.getDay());
            preparedStatement.setString(3, workSchedule.getTime());
            int status = preparedStatement.executeUpdate();
            if (status == 1) {
                resultSet = preparedStatement.getGeneratedKeys();
                if (resultSet.next()) {
                    workSchedule.setScheduleId(resultSet.getInt(1));
                    Schedule_employee.setSchedule_id(workSchedule.getScheduleId());
                    Schedule_employee.setEmp_id(employee_id);
                    Object status2 = addWork_schedule_employee(connection, Schedule_employee);
                    connection.commit();
                    if (status2 instanceof work_schedule_employee)
                        return workSchedule;
                } else
                    return this.sqlErrors.createDataErrors(1, "");
            } else
                return this.sqlErrors.createDataErrors(1, "");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(connection, preparedStatement);
        }
        return this.sqlErrors.createDataErrors(0, "");
    }

    public Object addWork_schedule_employee(Connection connection, work_schedule_employee workSchedule_employee) {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = connection.prepareStatement("insert into work_schedule_employee values(?,?)");
            preparedStatement.setInt(1, workSchedule_employee.getEmp_id());
            preparedStatement.setInt(2, workSchedule_employee.getSchedule_id());
            int status = preparedStatement.executeUpdate();
            if (status == 1) {
                return workSchedule_employee;
            } else
                return this.sqlErrors.createDataErrors(1, "");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            ConnectionClass.rollbackConnection(connection);
            return this.sqlErrors.createDataErrors(e.getErrorCode(), "");
        } finally {
            ConnectionClass.closeConnection(null, preparedStatement);
        }

    }
    public static void main(String args[]){
        WorkScheduleService service = new WorkScheduleService();
        WorkSchedule workSchedule = new WorkSchedule();
        workSchedule.setMarket_id(77);
        workSchedule.setDay("sturday");
        workSchedule.setTime("12:30 am - 12:30 pm ");
        System.out.println(service.saveEmployeeSchedule(workSchedule, 83));


    }
}
