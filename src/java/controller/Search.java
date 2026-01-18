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
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "Search", urlPatterns = {"/Search"})
public class Search extends HttpServlet {
@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    System.out.println("awaaa");
    Gson gson = new Gson();
    JsonObject searchdata = gson.fromJson(request.getReader(), JsonObject.class);
    
    String searchValue = searchdata.get("searchValue").getAsString(); // ✅ extract value

    SessionFactory sf = HibernateUtil.getSessionFactory();
    Session ses = sf.openSession();

    Criteria c1 = ses.createCriteria(Product.class);
    c1.add(Restrictions.ilike("title", "%" + searchValue + "%")); // ✅ correct search

    List<Product> productList = c1.list();

    JsonObject responseJson = new JsonObject();
    responseJson.addProperty("status", true);
    responseJson.add("productList", gson.toJsonTree(productList)); // ✅ send list to JS

    response.setContentType("application/json");
    response.getWriter().write(gson.toJson(responseJson));

    ses.close(); // ✅ good practice: close session
}

}
