package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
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

@WebServlet(name = "Store", urlPatterns = {"/Store"})
public class Store extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        JsonObject responseObject = new JsonObject();

        Criteria c1 = ses.createCriteria(Product.class);
        List<Product> productList = c1.list();

        boolean outOfStock = false;
        for (Product product : productList) {
            if (product.getQty() <= 0) {
                outOfStock = true;
                break;
            }
        }

        responseObject.addProperty("outofStock_status", outOfStock);
        responseObject.add("productList", gson.toJsonTree(productList));

        String responseJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseJson);
    }

}
