
package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.Orders;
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
import org.hibernate.criterion.Projections;

/**
 *
 * @author kavib
 */
@WebServlet(name = "CustomersByCityServlet", urlPatterns = {"/CustomersByCityServlet"})
public class CustomersByCityServlet extends HttpServlet {
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    JsonObject responseJson = new JsonObject();
    JsonArray cityArray = new JsonArray();
    JsonArray countArray = new JsonArray();

    SessionFactory sf = HibernateUtil.getSessionFactory();
    Session ses = sf.openSession();

    try {
        Criteria c = ses.createCriteria(Orders.class, "o")
                .createAlias("o.address", "addr")
                .createAlias("addr.city", "city")
                .setProjection(Projections.projectionList()
                    .add(Projections.groupProperty("city.city_name"))   // group by city name string
                    .add(Projections.countDistinct("o.user.id"), "userCount")
                )
                .addOrder(Order.desc("userCount")); // order by alias

        @SuppressWarnings("unchecked")
        List<Object[]> rows = c.list();

        for (Object[] row : rows) {
            cityArray.add((String) row[0]);              // city_name string
            countArray.add(((Number) row[1]).intValue());  // count of distinct users
        }

        responseJson.addProperty("status", true);
        responseJson.add("labels", cityArray);
        responseJson.add("data", countArray);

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
