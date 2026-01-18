/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Orders;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Projections;

/**
 *
 * @author kavib
 */
@WebServlet(name = "OrdersPerMonthServlet", urlPatterns = {"/OrdersPerMonthServlet"})
public class OrdersPerMonthServlet extends HttpServlet {
 @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseJson = new JsonObject();
        JsonArray labels = new JsonArray();
        JsonArray data = new JsonArray();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        try {
            Criteria c = ses.createCriteria(Orders.class, "o")
                    .setProjection(Projections.projectionList()
                            .add(Projections.groupProperty("createdAt"))
                    );

            @SuppressWarnings("unchecked")
            List<Date> dates = c.list();

            Map<String, Integer> monthCountMap = new TreeMap<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");

            // count orders per month
            for (Date date : dates) {
                if (date != null) {
                    String month = sdf.format(date);
                    monthCountMap.put(month, monthCountMap.getOrDefault(month, 0) + 1);
                }
            }

            for (Map.Entry<String, Integer> entry : monthCountMap.entrySet()) {
                labels.add(entry.getKey());
                data.add(entry.getValue());
            }

            responseJson.addProperty("status", true);
            responseJson.add("labels", labels);
            responseJson.add("data", data);

        } catch (Exception e) {
            e.printStackTrace();
            responseJson.addProperty("status", false);
            responseJson.addProperty("error", e.getMessage());
        } finally {
            ses.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(responseJson.toString());
    }
}
