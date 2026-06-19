import java.sql.*;
public class Employees {
    public static void main(String []args) throws Exception {
        String url= "jdbc:mysql://localhost:3306/mits";
        String user="root";
        String password="Deva@9347";
        try(Connection conn= DriverManager.getConnection(url,user,password)){
            System.out.println("Database connected successfully");
            Statement stmt= conn.createStatement();
            int s= stmt.executeUpdate("create table  emp2"+
                "(emp_id int primary key,"
                +"emp_name varchar(20),emp_jobroll varchar(20),emp_hire date, salary int);");
                System.out.println("Table created succefully"+s);

        }catch(SQLException e){
            e.printStackTrace();
    }

}
}
