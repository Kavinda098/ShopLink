package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.AddressDTO;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.Province;

import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "Address", urlPatterns = {"/AddressInsert"})
public class AddressInsert extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject address = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

// Check session user first
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            responseObject.addProperty("message", "Please Try Again! Login First");
        } else {
            try {
                // Safely get values from JSON
                String line_1 = address.has("line_1") ? address.get("line_1").getAsString().trim() : "";
                String line_2 = address.has("line_2") ? address.get("line_2").getAsString().trim() : "";
                String mobile = address.has("mobile") ? address.get("mobile").getAsString().trim() : "";
                String postal_code = address.has("postal_code") ? address.get("postal_code").getAsString().trim() : "";

                int city_id = (address.has("city") && !address.get("city").getAsString().isEmpty())
                        ? Integer.parseInt(address.get("city").getAsString()) : 0;

                int province_id = (address.has("province") && !address.get("province").getAsString().isEmpty())
                        ? Integer.parseInt(address.get("province").getAsString()) : 0;

                int user_id = user.getId();

                // Validate input
                if (line_1.isEmpty()) {
                    responseObject.addProperty("message", "Please Enter Address Line 1");
                } else if (line_2.isEmpty()) {
                    responseObject.addProperty("message", "Please Enter Address Line 2");
                } else if (mobile.isEmpty()) {
                    responseObject.addProperty("message", "Please Enter Mobile Number");
                } else if (!Util.isMobileValid(mobile)) {
                    responseObject.addProperty("message", "Please Enter Valid Mobile Number");
                } else if (city_id == 0) {
                    responseObject.addProperty("message", "Please Select City");
                } else if (province_id == 0) {
                    responseObject.addProperty("message", "Please Select Province");
                } else if (user_id == 0) {
                } else if (postal_code.isEmpty()) {
                    responseObject.addProperty("message", "Please Enter Postal code");
                } else if (user_id == 0) {
                    responseObject.addProperty("message", "Invalid User");
                } else {
                    // Hibernate logic
                    SessionFactory sf = HibernateUtil.getSessionFactory();
                    Session ses = sf.openSession();

                    City city = (City) ses.get(City.class, city_id);
                    Province province = (Province) ses.get(Province.class, province_id);
                    User searchUser = (User) ses.get(User.class, user_id);

                    Address addressData = new Address();
                    addressData.setLine_1(line_1);
                    addressData.setLine_2(line_2);
                    addressData.setMobile(mobile);
                    addressData.setPostal_code(postal_code);
                    addressData.setCity(city);
                    addressData.setProvince(province);
                    addressData.setUser(searchUser);

                    ses.beginTransaction();
                    ses.save(addressData);
                    ses.getTransaction().commit();

                    // Prepare DTO list
                    Criteria c1 = ses.createCriteria(Address.class);
                    List<Address> addressList = c1.list();
                    List<AddressDTO> dtoList = new ArrayList<>();
                    for (Address a : addressList) {
                        dtoList.add(new AddressDTO(a));
                    }

                    responseObject.addProperty("status", true);
                    responseObject.add("productList", gson.toJsonTree(dtoList));
                    responseObject.addProperty("message", "Address Updated Successfully");

                    ses.close(); // Important
                }

            } catch (NumberFormatException e) {
                responseObject.addProperty("message", "Invalid number format for city or province.");
            } catch (Exception e) {
                responseObject.addProperty("message", "An error occurred: " + e.getMessage());
            }
        }

// Send response
        String responseJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseJson);

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();

        User user = (User) request.getSession().getAttribute("user");
        int user_id = user.getId();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        Criteria c1 = ses.createCriteria(Address.class);
        c1.add(Restrictions.eq("user.id", user_id));
        List<Address> addressList = c1.list();

        responseObject.add("productList", gson.toJsonTree(addressList));

        String responseProduct = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseProduct);

    }

}
