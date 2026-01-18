package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Catergory;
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
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadIndexData", urlPatterns = {"/LoadIndexData"})
public class LoadIndexData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        List<Catergory> categoryList = ses.createCriteria(Catergory.class).list();

        JsonObject allProductsByCategory = new JsonObject();

        for (Catergory category : categoryList) {
            Criteria criteria = ses.createCriteria(Product.class);
            criteria.createAlias("catergory", "catergory");
            criteria.add(Restrictions.eq("catergory.id", category.getId()));
            criteria.setMaxResults(6);
            List<Product> productList = criteria.list();
            allProductsByCategory.add(category.getCatergory(), gson.toJsonTree(productList));
        }

        responseObject.add("productsByCategory", allProductsByCategory);
 responseObject.add("catergoryList",gson.toJsonTree(categoryList));
        String responseJson = gson.toJson(responseObject);

        response.setContentType("application/json");
        response.getWriter().write(responseJson);

        ses.close();

    }

}
