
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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.type.StandardBasicTypes;
@WebServlet(name = "MostSoldProductsServlet", urlPatterns = {"/MostSoldProductsServlet"})
public class MostSoldProductsServlet extends HttpServlet {

  @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject responseJson = new JsonObject();
        JsonArray productArray = new JsonArray();
        JsonArray quantityArray = new JsonArray();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        try {
            Criteria c = ses.createCriteria(OrderItems.class, "oi")
                    .createAlias("oi.product", "p")
                    .setProjection(Projections.projectionList()
                            .add(Projections.groupProperty("p.title"))
                            .add(Projections.sum("oi.qty").as("totalQty")) // alias the sum
                    )
                    .addOrder(Order.desc("totalQty")) // order by the alias
                    .setMaxResults(10);

            @SuppressWarnings("unchecked")
            List<Object[]> rows = c.list();

            for (Object[] row : rows) {
                productArray.add((String) row[0]);
                quantityArray.add(((Number) row[1]).intValue());
            }

            responseJson.addProperty("status", true);
            responseJson.add("labels", productArray);
            responseJson.add("data", quantityArray);

        } catch (Exception e) {
            e.printStackTrace();
            responseJson.addProperty("status", false);
            responseJson.addProperty("error", e.getMessage());
        }
            ses.close();
        

        response.setContentType("application/json");
        response.getWriter().write(responseJson.toString());
    }
}
