package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Criteria;
import org.hibernate.type.Type;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.criterion.Projections;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "OverView", urlPatterns = {"/OverView"})
public class OverView extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();
        PrintWriter out = resp.getWriter();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        try {
            // 1. Get all OrderItems with their Products
            Criteria c = ses.createCriteria(OrderItems.class, "oi")
                    .createAlias("oi.product", "p");

            @SuppressWarnings("unchecked")
            List<OrderItems> orderItemList = c.list();

            double totalRevenue = 0.0;

            // 2. Calculate total revenue = qty * product.price
            for (OrderItems oi : orderItemList) {
                int qty = oi.getQty();
                Product product = oi.getProduct();

                if (product != null && product.getPrice() != null) {
                    totalRevenue += qty * product.getPrice();
                }
            }

            //  Get total order
            Criteria c1 = ses.createCriteria(Orders.class)
                    .setProjection(Projections.rowCount());

            Long totalOrders = (Long) c1.uniqueResult();
            //  Get total order
            
            //  Get total order
            Criteria c2 = ses.createCriteria(User.class)
                    .setProjection(Projections.rowCount());

            Long totalUsers = (Long) c2.uniqueResult();
            //  Get total order

            responseJson.addProperty("status", true);
            responseJson.addProperty("totalRevenue", totalRevenue);
            responseJson.addProperty("totalOrders", totalOrders);
            responseJson.addProperty("totalUsers", totalUsers);

        } catch (Exception e) {
            e.printStackTrace();
            responseJson.addProperty("status", false);
            responseJson.addProperty("error", e.getMessage());
        } 
            ses.close();
        

        resp.setContentType("application/json");
        out.print(gson.toJson(responseJson));
        out.flush();
    }
}
