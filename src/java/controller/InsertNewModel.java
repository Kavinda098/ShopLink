package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.HibernateUtil;
import hibernate.Model;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "InsertNewModel", urlPatterns = {"/InsertNewModel"})
public class InsertNewModel extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
response.setContentType("application/json");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();

        try {
            JsonObject modelData = gson.fromJson(request.getReader(), JsonObject.class);

            String modelName = modelData.has("modelName") ? modelData.get("modelName").getAsString().trim() : "";
            int brandId = modelData.has("brandName") ? modelData.get("brandName").getAsInt() : 0;

            if (modelName.isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Please Enter Model Name First");

            } else if (brandId == 0) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Please Select Brand");

            } else {
                SessionFactory sf = HibernateUtil.getSessionFactory();
                try {
                    Session ses = sf.openSession();
                    Transaction tx = ses.beginTransaction();

                    Criteria c1 = ses.createCriteria(Brand.class);
                    c1.add(Restrictions.eq("id", brandId));
                    List<Brand> brandList = c1.list();

                    if (!brandList.isEmpty()) {
                        Brand brand = brandList.get(0);

                        Model model = new Model();
                        model.setName(modelName);
                        model.setBrand(brand);

                        ses.save(model);
                        tx.commit();

                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Model added successfully");

                    } else {
                        tx.rollback();
                        responseObject.addProperty("status", false);
                        responseObject.addProperty("message", "Brand not found");
                    }
                } catch (Exception e) {
                    // Handle session or transaction exceptions
                    responseObject.addProperty("status", false);
                    responseObject.addProperty("message", "Error saving model: " + e.getMessage());
                }
            }

        } catch (Exception ex) {
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Invalid request data");
        }

        response.getWriter().write(gson.toJson(responseObject));

    }
}
