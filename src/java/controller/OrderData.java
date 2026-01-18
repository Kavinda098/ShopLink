package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(name = "OrderData", urlPatterns = {"/OrderData"})
public class OrderData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session hibernateSession = sessionFactory.openSession();

        JsonObject responseObject = new JsonObject();
        Gson gson = new Gson();
        responseObject.addProperty("status", false);

        try {
            Criteria orderCriteria = hibernateSession.createCriteria(Orders.class);
            List<Orders> orderList = orderCriteria.list();

            JsonArray orderArray = new JsonArray();

            for (Orders order : orderList) {
                Criteria itemsCriteria = hibernateSession.createCriteria(OrderItems.class);
                itemsCriteria.add(Restrictions.eq("orders.id", order.getId()));
                List<OrderItems> items = itemsCriteria.list();

                BigDecimal total = BigDecimal.ZERO;
                for (OrderItems it : items) {
                    Product p = it.getProduct();
                    if (p != null) {
                        Number priceNum = (Number) p.getPrice();
                        BigDecimal price = priceNum == null ? BigDecimal.ZERO :
                                new BigDecimal(priceNum.toString());
                        total = total.add(price.multiply(BigDecimal.valueOf(it.getQty())));
                    }
                }

                JsonObject orderJson = new JsonObject();
                orderJson.addProperty("id", order.getId());
                User u = order.getUser();
                orderJson.addProperty("customerName",
                        (u != null && u.getFirst_name() != null) ? u.getFirst_name() : "");
                orderJson.addProperty("createdAt",
                        order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");
                orderJson.addProperty("total", total.doubleValue());

                orderArray.add(orderJson);
            }

            responseObject.add("orderList", orderArray);
            responseObject.addProperty("status", true);

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", e.getMessage());
        } finally {
            hibernateSession.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
