package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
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

@WebServlet(name = "AddBrand", urlPatterns = {"/AddBrand"})
public class AddBrand extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();

        JsonObject jsonCategory = gson.fromJson(request.getReader(), JsonObject.class);
        String brandName = jsonCategory.get("brandName").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("Status", false);

        if (brandName.isEmpty()) {
            responseObject.addProperty("message", "Please Enter Bramd Name");
        } else {

            Criteria c1 = ses.createCriteria(Brand.class);
            c1.add(Restrictions.eq("name", brandName));

            if (c1.list().isEmpty()) {
                Brand brand = new Brand();
                brand.setBrand(brandName);

                Transaction tr = ses.beginTransaction();
                ses.save(brand);
                tr.commit();
                ses.close();

                responseObject.addProperty("Status", true);
                responseObject.addProperty("message", "Brand added Successfully");
            } else {
                responseObject.addProperty("message", "Brand Already Added");

            }

        }

        String responseJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseJson);

    }

}
