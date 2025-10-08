package com.kiran.businesslogic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kiran.entities.Vendor;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class VendorOperation {

    public Connection conn;
    public Statement stmt;
    public ResultSet rs;
    String url;
    String user;
    String password;

    @PostConstruct
    public void startConnection() {
        this.url = "";
        this.user = "";
        this.password = "";

        String vcap_service = System.getenv("VCAP_SERVICES");
        System.out.println(vcap_service);
        if (vcap_service != null && vcap_service.length() > 0) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(vcap_service);
                JsonNode serviceRoot = root.path("hanatrial").path(0).path("credentials");

                this.url = serviceRoot.path("url").asText();
                this.user = serviceRoot.path("user").asText();
                this.password = serviceRoot.path("password").asText();

                conn = DriverManager.getConnection(this.url, this.user, this.password);
                stmt = conn.createStatement();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error in VCAP_SERVICE or DB connection Failed");
            }
        }
    }

    public List<Vendor> getAllVendors() {
        List<Vendor> VendorList = new ArrayList<>();

        try {
            rs = stmt.executeQuery("SELECT top 100 * from Vendor");

            while (rs.next()) {
                VendorList.add(new Vendor(rs.getLong("ID"), rs.getString("FIRSTNAME"), rs.getString("LASTNAME"),
                        rs.getString("COMPANYNAME"), rs.getString("WEBSITE"), rs.getString("EMAIL"),
                        rs.getString("VSTATUS"), rs.getString("GSTNUMBER")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return VendorList;
    }

    public Vendor createVendor(Vendor payload) throws SQLException {
        String lv_query = "INSERT INTO Vendor (id, firstname, lastname) VALUES('" + payload.getId() + "','"
                + payload.getFirstName() + "','" + payload.getLastName() + "')";
        int row = stmt.executeUpdate(lv_query);

        return payload;
    }

    public Vendor getSingleVendor(String id) throws SQLException {

        Vendor VendorObj = new Vendor();
        rs = stmt.executeQuery("SELECT * from Vendor  where id =" + id);

        while (rs.next()) {
            VendorObj.setId(rs.getLong("FIRSTNAME"));
            VendorObj.setFirstName(rs.getString("FIRSTNAME"));
            VendorObj.setLastName(rs.getString("LASTNAME"));
            VendorObj.setEmail(rs.getString("EMAIL"));
            VendorObj.setCompanyName(rs.getString("COMPANYNAME"));
            VendorObj.setGstNo(rs.getString("GSTNUMBER"));
        }
        return VendorObj;
    }

    @PreDestroy
    public void endConnection() throws SQLException {
        if (rs != null)
            rs.close();
        if (stmt != null)
            stmt.close();
        if (conn != null)
            conn.close();
    }
}
