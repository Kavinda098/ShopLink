package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Product;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import jdk.internal.org.jline.terminal.Attributes;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject resposneObject = new JsonObject();
        resposneObject.addProperty("status", false);

        String parameter = request.getParameter("id");

        if (Util.isInteger(parameter)) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session ses = sf.openSession();

            int productId = Integer.parseInt(parameter);
            try {
                Product product = (Product) ses.get(Product.class, productId);
                Criteria c1 = ses.createCriteria(Product.class);
                
                product.getUser().setEmail(null);
                product.getUser().setEmail(null);
                product.getUser().setVerification_code(null);
                product.getUser().setId(-1);
                product.getUser().setCreated_at(null);

                if(product.getQty()<= 0){
                resposneObject.addProperty("outstock_status", true);
                }
                
                Criteria c2 = ses.createCriteria(Model.class);
                c2.add(Restrictions.eq("brand", product.getModel().getBrand()));
                List<Model> modelList = c2.list();

                Criteria c3 = ses.createCriteria(Product.class);
                c3.add(Restrictions.in("model", modelList));
                c3.add(Restrictions.ne("id", product.getId()));
                c2.setMaxResults(6);
                List<Product> productList = c3.list();

                for (Product p : productList) {
                    p.getUser().setEmail(null);
                    p.getUser().setPassword(null);
                    p.getUser().setVerification_code(null);
                    p.getUser().setId(-1);
                    p.getUser().setCreated_at(null);
                }

                resposneObject.add("productList", gson.toJsonTree(productList));
                resposneObject.add("product", gson.toJsonTree(product));
                resposneObject.addProperty("status", true);
                System.out.println("ok");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            resposneObject.addProperty("message", "Product Not Found");
        }
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(resposneObject));
    }

}
