package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.Product;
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

@WebServlet(name = "OrderItemData", urlPatterns = {"/OrderItemData"})
public class OrderItemData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session hibernateSession = sessionFactory.openSession();

        JsonObject responseObject = new JsonObject();
        Gson gson = new Gson();
        responseObject.addProperty("status", false);

        try {
            String orderIdParam = request.getParameter("orderId");
            if (orderIdParam == null) {
                responseObject.addProperty("message", "orderId is required");
            } else {
                int orderId = Integer.parseInt(orderIdParam);

                Criteria itemsCriteria = hibernateSession.createCriteria(OrderItems.class);
                itemsCriteria.add(Restrictions.eq("orders.id", orderId));
                List<OrderItems> items = itemsCriteria.list();

                JsonArray itemsArray = new JsonArray();

                for (OrderItems it : items) {
                    Product p = it.getProduct();
                    BigDecimal price = BigDecimal.ZERO;
                    String productName = "";

                    if (p != null) {
                        Number priceNum = (Number) p.getPrice();
                        price = priceNum == null ? BigDecimal.ZERO :
                                new BigDecimal(priceNum.toString());
                        productName = p.getTitle();
                    }

                    BigDecimal total = price.multiply(BigDecimal.valueOf(it.getQty()));

                    JsonObject itemJson = new JsonObject();
                    itemJson.addProperty("productName", productName);
                    itemJson.addProperty("qty", it.getQty());
                    itemJson.addProperty("price", price.doubleValue());
                    itemJson.addProperty("total", total.doubleValue());

                    itemsArray.add(itemJson);
                }

                responseObject.add("orderItemList", itemsArray);
                responseObject.addProperty("status", true);
            }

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
