package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.Delivery_type;
import hibernate.HibernateUtil;
import hibernate.Province;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadCheckoutData", urlPatterns = {"/LoadCheckoutData"})
public class LoadCheckoutData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("awaaa");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            responseObject.addProperty("message", "UnAuthorized User! Please Login First");

        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c1 = s.createCriteria(Address.class);
            c1.add(Restrictions.eq("user", user));
            c1.addOrder(Order.desc("id"));

            if (c1.list().isEmpty()) {
                responseObject.addProperty("message",
                        " Please filling your shipping address");

            } else {
                   List<Address> addressList =  c1.list();
                   for(Address address:addressList){
                    address.getUser().setEmail(null);
                address.getUser().setPassword(null);
                address.getUser().setVerification_code(null);
                address.getUser().setId(-1);
                address.getUser().setCreated_at(null);
                   }
                responseObject.addProperty("status", true);
                responseObject.add("userAddress", gson.toJsonTree(addressList));
            }
            //search City
             Criteria c2 = s.createCriteria(City.class);
            c2.addOrder(Order.asc("city_name"));
            List<City> cityList = c2.list();
            responseObject.add("cityList", gson.toJsonTree(cityList));
            
            //search provice
             Criteria c3 = s.createCriteria(Province.class);
            c2.addOrder(Order.asc("province_name"));
            List<Province> provinceList = c3.list();
            responseObject.add("provinceList", gson.toJsonTree(provinceList));
            
              Criteria c4 = s.createCriteria(Cart.class);
              c4.add(Restrictions.eq("user", user));
            List<Cart> cartList = c4.list();
            
             if (cartList.isEmpty()) {
                responseObject.addProperty("message", "Your Cart is Empty");
             }else{
              for (Cart cart : cartList) {
                    cart.setUser(null); // ignore user details in cart
                    cart.getProduct().setUser(null); // ignore seller information
                }
              
               Criteria c5 = s.createCriteria(Delivery_type.class);
                List<Delivery_type> deliveryTypes = c5.list();
                responseObject.add("deliveryTypes", gson.toJsonTree(deliveryTypes));
                responseObject.add("cartList", gson.toJsonTree(cartList));
                responseObject.addProperty("status", true); 
             }
             s.close();

        }
        
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
