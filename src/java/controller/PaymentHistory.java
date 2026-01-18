
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.Orders;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "PaymentHistory", urlPatterns = {"/PaymentHistory"})
public class PaymentHistory extends HttpServlet {

   
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();

        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("user") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "User not logged in");
            writeJsonResponse(response, gson.toJson(responseObject));
            return;
        }

        User loggedInUser = (User) httpSession.getAttribute("user");

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        try {
            // Fetch orders for the user
            Criteria orderCriteria = ses.createCriteria(Orders.class);
            orderCriteria.add(Restrictions.eq("user", loggedInUser));
            List<Orders> orders = orderCriteria.list();

            // Prepare payment history list (each element = 1 order with items)
            List<Map<String, Object>> paymentHistory = new ArrayList<>();

            for (Orders order : orders) {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("orderId", order.getId());
                orderMap.put("orderDate", order.getCreatedAt() != null ? order.getCreatedAt().getTime() : 0);

                // Fetch order items for this order
                Criteria itemCriteria = ses.createCriteria(OrderItems.class);
                itemCriteria.add(Restrictions.eq("orders", order));
                List<OrderItems> orderItems = itemCriteria.list();

                List<Map<String, Object>> itemsList = new ArrayList<>();
                for (OrderItems item : orderItems) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("productName", item.getProduct() != null ? item.getProduct().getTitle(): "N/A");
                    // Assuming your Product entity has a getPrice() method or you have price field somewhere:
                    itemMap.put("price", item.getProduct() != null ? item.getProduct().getPrice() : 0.0);
                    itemMap.put("quantity", item.getQty());

                    itemsList.add(itemMap);
                }

                orderMap.put("items", itemsList);
                paymentHistory.add(orderMap);
            }

            responseObject.addProperty("status", true);
            responseObject.add("paymentHistory", gson.toJsonTree(paymentHistory));

            writeJsonResponse(response, gson.toJson(responseObject));
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred.");
            writeJsonResponse(response, gson.toJson(responseObject));
        } finally {
            ses.close();
        }
    }

    private void writeJsonResponse(HttpServletResponse response, String json) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.write(json);
        out.flush();
    }
}

