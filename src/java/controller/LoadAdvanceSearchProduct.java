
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


@WebServlet(name = "LoadAdvanceSearchProduct", urlPatterns = {"/LoadAdvanceSearchProduct"})
public class LoadAdvanceSearchProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse respone) throws ServletException, IOException {
       
       String catergory_id =  request.getParameter("cat_id");
         System.out.println(catergory_id);
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        
        SessionFactory sf  = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        
       
        
        Criteria c2 = s.createCriteria(Product.class);
        c2.add(Restrictions.eq("catergory.id",Integer.parseInt(catergory_id)));
        List<Product> productList = c2.list();
        
        responseObject.add("productList", gson.toJsonTree(productList));
        
        
    String responseText = gson.toJson(responseObject);
    respone.setContentType("application/json");
    respone.getWriter().write(responseText);
    }
    

}
