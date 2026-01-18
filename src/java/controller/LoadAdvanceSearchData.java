package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Catergory;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Product;
import hibernate.Quality;
import hibernate.Status;
import hibernate.storage;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import static jdk.internal.org.jline.utils.Colors.s;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadAdvanceSearchData", urlPatterns = {"/LoadAdvanceSearchData"})
public class LoadAdvanceSearchData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("ojkkk"
                + "");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        //search-brands
        Criteria c1 = ses.createCriteria(Brand.class);
        List<Brand> brandList = c1.list();
        
        //search catergory
        Criteria c2 = ses.createCriteria(Catergory.class);
        List<Catergory> catergoryList = c2.list();
        
        //search color
        Criteria c3 = ses.createCriteria(Color.class);
        List<Color> colorList = c3.list();
        
        //search condition
        Criteria c4 = ses.createCriteria(Quality.class);
        List<Quality> qualityList = c4.list();
        
        //search Storage
        Criteria c5 = ses.createCriteria(storage.class);
        List<storage> storageList = c5.list();
        
        //search Model
        Criteria c6 = ses.createCriteria(Model.class);
        List<Model> modelList = c6.list();
        
        // search product
        Status status = (Status) ses.get(Status.class, 1);
        Criteria c7 = ses.createCriteria(Product.class);
        c7.addOrder(Order.desc("id"));
        c7.add(Restrictions.eq("status", status));
        responseObject.addProperty("allproductCount", c7.list().size());
        
        c7.setFirstResult(0);
        c7.setMaxResults(6);
        
        List<Product> productList = c7.list();
        for(Product product:productList){
            product.setUser(null);
        }
        
             responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("modelList", gson.toJsonTree(modelList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("storageList", gson.toJsonTree(storageList));
        responseObject.add("qualityList", gson.toJsonTree(qualityList));
        responseObject.add("catergoryList", gson.toJsonTree(catergoryList));
        responseObject.add("productList", gson.toJsonTree(productList));
        
        responseObject.addProperty("status", true);
        
        
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        ses.close();
    }
}
