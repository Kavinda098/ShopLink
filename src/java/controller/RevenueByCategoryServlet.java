package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;


import org.hibernate.criterion.Projections;

@WebServlet(name = "RevenueByCategoryServlet", urlPatterns = {"/RevenueByCategoryServlet"})
public class RevenueByCategoryServlet extends HttpServlet {

@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    JsonObject responseJson = new JsonObject();
    JsonArray categoryArray = new JsonArray();
    JsonArray revenueArray = new JsonArray();

    SessionFactory sf = HibernateUtil.getSessionFactory();
    Session ses = sf.openSession();

    try {
        // HQL query to calculate revenue grouped by category
        String hql = "select c.catergory, sum(oi.qty * p.price) " +
                     "from OrderItems oi " +
                     "join oi.product p " +
                     "join p.catergory c " +
                     "group by c.catergory " +
                     "order by sum(oi.qty * p.price) desc";

        @SuppressWarnings("unchecked")
        List<Object[]> rows = ses.createQuery(hql).setMaxResults(10).list();

        for (Object[] row : rows) {
            categoryArray.add((String) row[0]);
            Number revenue = (Number) row[1];
            revenueArray.add(revenue != null ? revenue.doubleValue() : 0);
        }

        responseJson.addProperty("status", true);
        responseJson.add("labels", categoryArray);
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
