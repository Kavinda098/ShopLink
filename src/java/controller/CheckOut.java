package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.Delivery_type;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.Province;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.PayHere;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "CheckOut", urlPatterns = {"/CheckOut"})
public class CheckOut extends HttpServlet {
    
    private static final int SELECTOR_DEFAULT_VALUE = 0;
    private static final int ORDER_PENDING = 5;
    private static final int WITHIN_COLOMBO = 1;
    private static final int OUT_OF_COLOMBO = 2;
    private static final int RATING_DEFAULT_VALUE = 0;
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("awaa servlet");
        Gson gson = new Gson();
        JsonObject requJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        
        boolean isCurrentAddress = requJsonObject.get("isCurrentAddress").getAsBoolean();
        String firstName = requJsonObject.get("firstName").getAsString();
        String lastName = requJsonObject.get("lastName").getAsString();
        String citySelect = requJsonObject.get("citySelect").getAsString();
        String provinceSelect = requJsonObject.get("provinceSelect").getAsString();
        String lineOne = requJsonObject.get("lineOne").getAsString();
        String lineTwo = requJsonObject.get("lineTwo").getAsString();
        String postalCode = requJsonObject.get("postalCode").getAsString();
        String mobile = requJsonObject.get("mobile").getAsString();
        
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();
        
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        User user = (User) request.getSession().getAttribute("user");
        
        if (user == null) {
            responseObject.addProperty("message", "Session expired! Please log in again");
            
        } else {
            if (firstName.isEmpty()) {
                responseObject.addProperty("message", "First Name is required.");
            } else if (lastName.isEmpty()) {
                responseObject.addProperty("message", "Last Name is required.");
            } else if (mobile.isEmpty()) {
                responseObject.addProperty("message", "Mobile is required.");
            } else if (!Util.isMobileValid(mobile)) {
                responseObject.addProperty("message", "Mobile is Not valid.Please enter valid Mobile Number");
            } else if (lineOne.isEmpty()) {
                responseObject.addProperty("message", "Address Line one is Empty");
            } else if (lineTwo.isEmpty()) {
                responseObject.addProperty("message", "Address Line Two is Empty");
            } else if (citySelect.equals("0")) {
                responseObject.addProperty("message", "Please Selecter city");
            } else if (provinceSelect.equals("0")) {
                responseObject.addProperty("message", "Please Selecter Province");
            } else if (postalCode.length()>5) {
                responseObject.addProperty("message", "Postal code is Lenth is less than 5");
            } else if (!Util.isInteger(citySelect)) {
                responseObject.addProperty("message", "Invalid city");
            } else if (Integer.parseInt(citySelect) == CheckOut.SELECTOR_DEFAULT_VALUE) {
                responseObject.addProperty("message", "Invalid city");
            } else {
                City city = (City) s.get(City.class, Integer.valueOf(citySelect));
                Province province = (Province) s.get(Province.class, Integer.valueOf(provinceSelect));
                if (city == null) {
                    responseObject.addProperty("message", "Invalid city name");
                } else {
                    if (lineOne.isEmpty()) {
                        responseObject.addProperty("message", "Address line one is required");
                    } else if (lineTwo.isEmpty()) {
                        responseObject.addProperty("message", "Address line two is required");
                    } else if (postalCode.isEmpty()) {
                        responseObject.addProperty("message", "Your postal code is required");
                    } else if (!Util.isCodeValid(postalCode)) {
                        responseObject.addProperty("message", "Invalid postal code number");
                    } else if (mobile.isEmpty()) {
                        responseObject.addProperty("message", "Mobile number is required");
                    } else {
                        Address address = new Address();
//                        address.setFirstName(firstName);
//                        address.setLastName(lastName);
                       
                        address.setLine_1(lineOne);
                        address.setLine_2(lineTwo);
                        address.setMobile(mobile);
                        address.setPostal_code(postalCode);
                        address.setUser(user);
                        address.setCity(city);
                        
                        address.setProvince(province);
                        
                        s.save(address);
                        s.flush();                        
                        processCheckout(s, tr, user, address, responseObject);
                    }
                }
                
            }
            
        }
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        
    }
    
    private void processCheckout(Session s,
            Transaction tr,
            User user,
            Address address,
            JsonObject responseObject) {
        
        try {
            Orders orders = new Orders();
            orders.setAddress(address);
            orders.setCreatedAt(new Date());
            orders.setUser(user);
            
            int orderId = (int) s.save(orders);
            s.flush();

            orders = (Orders) s.get(Orders.class, orderId); // Reload managed entity with full data

            Criteria c1 = s.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();
            
            if (cartList.isEmpty()) {
                responseObject.addProperty("message", "Your cart is empty.");
                tr.rollback();
                return;
            }
            
            OrderStatus orderStatus = (OrderStatus) s.get(OrderStatus.class, CheckOut.ORDER_PENDING);
            Delivery_type withInColombo = (Delivery_type) s.get(Delivery_type.class, CheckOut.WITHIN_COLOMBO);
            Delivery_type outOfColombo = (Delivery_type) s.get(Delivery_type.class, CheckOut.OUT_OF_COLOMBO);
            
            double amount = 0;
            StringBuilder itemsBuilder = new StringBuilder();
            
            for (Cart cart : cartList) {
                Product product = cart.getProduct();
                int qty = cart.getQty();
                
                double deliveryCharge = 0;
                Delivery_type deliveryType = address.getCity().getCity_name().equalsIgnoreCase("Colombo")
                        ? withInColombo : outOfColombo;
                deliveryCharge = qty * deliveryType.getPrice();
                
                amount += qty * product.getPrice() + deliveryCharge;
                
                OrderItems orderItems = new OrderItems();
                orderItems.setOrders(orders);
                orderItems.setProduct(product);
                orderItems.setQty(qty);
                orderItems.setOrderStatus(orderStatus);
                orderItems.setDeliveryTypes(deliveryType);
                orderItems.setRating(CheckOut.RATING_DEFAULT_VALUE);
                
                itemsBuilder.append(product.getTitle()).append(" x ").append(qty).append(", ");

                // Save order item
                s.save(orderItems);

                // Update product quantity
                product.setQty(product.getQty() - qty);
                s.update(product);

                // Remove item from cart
                s.delete(cart);
            }
            
            tr.commit();

            // === PAYHERE Setup ===
            String merchantId = "1226878";
            String merchantSecret = "NDc1Njc4OTU4MTY4NTE3OTc1MDE1OTQ2MDAyMjYxMTkxMDA2MDI1";
            String orderID = "#000" + orderId;
            String currency = "LKR";
            String formattedAmount = new DecimalFormat("0.00").format(amount);
            String merchantSecretMD5 = PayHere.generateMD5(merchantSecret);
            String hash = PayHere.generateMD5(merchantId + orderID + formattedAmount + currency + merchantSecretMD5);
            
            JsonObject payHereJson = new JsonObject();
            payHereJson.addProperty("sandbox", true);
            payHereJson.addProperty("merchant_id", merchantId);
            payHereJson.addProperty("return_url", "http://localhost:8080/Smarttrade/PaymentSuccess");
            payHereJson.addProperty("cancel_url", "http://localhost:8080/Smarttrade/PaymentCancel");
            payHereJson.addProperty("notify_url", "http://localhost:8080/Smarttrade/VerifyPayments");
            
            payHereJson.addProperty("order_id", orderID);
            payHereJson.addProperty("items", itemsBuilder.toString());
            payHereJson.addProperty("amount", formattedAmount);
            payHereJson.addProperty("currency", currency);
            payHereJson.addProperty("hash", hash);
            
            payHereJson.addProperty("first_name", user.getFirst_name());
            payHereJson.addProperty("last_name", user.getLast_name());
            payHereJson.addProperty("email", user.getEmail());
            
            payHereJson.addProperty("phone", address.getMobile());
            payHereJson.addProperty("address", address.getLine_1() + ", " + address.getLine_2());
            payHereJson.addProperty("city", address.getCity().getCity_name());
            payHereJson.addProperty("country", "Sri Lanka");
            
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Checkout completed");
            responseObject.add("payhereJson", new Gson().toJsonTree(payHereJson));
            
        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Something went wrong during checkout.");
            tr.rollback();
        }
    }
    
}
