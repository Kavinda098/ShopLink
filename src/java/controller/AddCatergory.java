package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Catergory;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AddCatergory", urlPatterns = {"/AddCatergory"})
public class AddCatergory extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse resposne) throws ServletException, IOException {
        Gson gson = new Gson();

        JsonObject jsonCategory = gson.fromJson(request.getReader(), JsonObject.class);
        String categoryName = jsonCategory.get("categoryName").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("Status", false);

        if (categoryName.isEmpty()) {
            responseObject.addProperty("message", "Please Enter Category Name");
        } else {
            
            Criteria c1 = ses.createCriteria(Catergory.class);
            c1.add(Restrictions.eq("catergory", categoryName));
            
            if(c1.list().isEmpty()){
             Catergory category = new Catergory();
            category.setCatergory(categoryName);

            Transaction tr = ses.beginTransaction(); 
            ses.save(category);                     
            tr.commit();                    
            ses.close();                            

            responseObject.addProperty("Status", true);
            responseObject.addProperty("message", "Category added Successfully");
            }else{
             responseObject.addProperty("message", "Catergory Already Added");

            }
           
        }
        
        String responseJson = gson.toJson(responseObject);
        resposne.setContentType("application/json");
        resposne.getWriter().write(responseJson);

    }

}
