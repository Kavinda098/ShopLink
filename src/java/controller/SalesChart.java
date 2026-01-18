
package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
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
import org.hibernate.type.StandardBasicTypes;


@WebServlet(name = "SalesChart", urlPatterns = {"/SalesChart"})
public class SalesChart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseJson = new JsonObject();
        JsonArray dateArray = new JsonArray();
        JsonArray revenueArray = new JsonArray();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        try {
            // Load all OrderItems with Order date and Product price
            Criteria c = ses.createCriteria(OrderItems.class, "oi")
                    .createAlias("oi.product", "p")
                    .createAlias("oi.orders", "o")
                    .setProjection(Projections.projectionList()
                            .add(Projections.groupProperty("o.createdAt"))
                            .add(Projections.groupProperty("oi.id"))
                            .add(Projections.property("oi.qty"))
                            .add(Projections.property("p.price"))
                    );

            @SuppressWarnings("unchecked")
            List<Object[]> rows = c.list();

            // Map to group revenue by createdDate
            Map<String, Double> revenueMap = new TreeMap<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (Object[] row : rows) {
                Date createdDate = (Date) row[0];
                Integer qty = (Integer) row[2];
                Double price = (Double) row[3];

                if (createdDate != null && qty != null && price != null) {
                    String dateKey = sdf.format(createdDate);
                    double revenue = qty * price;

                    revenueMap.put(dateKey, revenueMap.getOrDefault(dateKey, 0.0) + revenue);
                }
            }

            // Convert to JSON
            for (Map.Entry<String, Double> entry : revenueMap.entrySet()) {
                dateArray.add(entry.getKey());
                revenueArray.add(entry.getValue());
            }

            responseJson.addProperty("status", true);
            responseJson.add("labels", dateArray);
            responseJson.add("data", revenueArray);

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
