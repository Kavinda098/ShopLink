import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/LoadBrand")
public class LoadBrand extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        JsonObject responseObject = new JsonObject();

        try {
            // Fetch all brands ordered by name (optional)
            Criteria c1 = session.createCriteria(Brand.class);
            c1.addOrder(Order.asc("name"));
            List<Brand> brandList = c1.list();

            // Convert list to JSON array
            JsonArray brandArray = new JsonArray();
            for (Brand b : brandList) {
                JsonObject brandJson = new JsonObject();
                brandJson.addProperty("id", b.getId());    // Make sure Brand has getId()
                brandJson.addProperty("name", b.getBrand()); // Make sure Brand has getName()
                brandArray.add(brandJson);
            }

            // Add to response object
            responseObject.add("brandList", brandArray);

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load brands");
        } finally {
            session.close();
        }

        // Send JSON response
        String responseJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseJson);
    }
}
