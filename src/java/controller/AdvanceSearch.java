package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.*;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.*;

import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AdvanceSearch", urlPatterns = {"/AdvanceSearch"})
public class AdvanceSearch extends HttpServlet {

    private static final int MAX_RESULT = 6;
    private static final int ACTIVE_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        
            Criteria c1 = session.createCriteria(Product.class);

            // Brand
            if (requestJsonObject.has("brandName") && !requestJsonObject.get("brandName").getAsString().isEmpty()) {
                String brandName = requestJsonObject.get("brandName").getAsString();

                Criteria c2 = session.createCriteria(Brand.class);
                c2.add(Restrictions.eq("name", brandName));
                Brand brand = (Brand) c2.uniqueResult();

                if (brand != null) {
                    Criteria c3 = session.createCriteria(Model.class);
                    c3.add(Restrictions.eq("brand", brand));
                    List<Model> modelList = c3.list();

                    if (!modelList.isEmpty()) {
                        c1.add(Restrictions.in("model", modelList));
                    }
                }
            }

            // Condition (Quality)
            if (requestJsonObject.has("conditionName") && !requestJsonObject.get("conditionName").getAsString().isEmpty()) {
                String qualityValue = requestJsonObject.get("conditionName").getAsString();

                Criteria c4 = session.createCriteria(Quality.class);
                c4.add(Restrictions.eq("value", qualityValue));
                Quality quality = (Quality) c4.uniqueResult();

                if (quality != null) {
                    c1.add(Restrictions.eq("quality", quality));
                }
            }

            // Color
            if (requestJsonObject.has("colorName") && !requestJsonObject.get("colorName").getAsString().isEmpty()) {
                String colorName = requestJsonObject.get("colorName").getAsString();

                Criteria c5 = session.createCriteria(Color.class);
                c5.add(Restrictions.eq("value", colorName));
                Color color = (Color) c5.uniqueResult();

                if (color != null) {
                    c1.add(Restrictions.eq("color", color));
                }
            }

            // Storage
            if (requestJsonObject.has("storageValue") && !requestJsonObject.get("storageValue").getAsString().isEmpty()) {
                String storageValue = requestJsonObject.get("storageValue").getAsString();

                Criteria c6 = session.createCriteria(storage.class);
                c6.add(Restrictions.eq("value", storageValue));
                storage storageEntity = (storage) c6.uniqueResult();

                if (storageEntity != null) {
                    c1.add(Restrictions.eq("storage", storageEntity));
                }
            }

            // Price
            if (requestJsonObject.has("selectedPrice")) {
                double selectedPrice = requestJsonObject.get("selectedPrice").getAsDouble();
                c1.add(Restrictions.le("price", selectedPrice)); // ≤ selected price
            }

            // Status = active
            Status status = (Status) session.get(Status.class, ACTIVE_ID);
            c1.add(Restrictions.eq("status", status));

            // Total product count before pagination
            int  totalProductCount  =  c1.list().size();
            responseObject.addProperty("allProductCount", c1.list().size());

            // Pagination
            if (requestJsonObject.has("firstResult")) {
                int firstResult = requestJsonObject.get("firstResult").getAsInt();
                c1.setFirstResult(firstResult);
                c1.setMaxResults(MAX_RESULT);
            }

            // Pagination calculation
int totalPages = (int) Math.ceil((double) totalProductCount / MAX_RESULT);
responseObject.addProperty("totalPages", totalPages);
            
            List<Product> productList = c1.list();
            for (Product product : productList) {
                product.setUser(null); // remove user ref to avoid JSON circular reference
            }

            responseObject.add("productList", gson.toJsonTree(productList));
            responseObject.addProperty("status", true);
      
            session.close();
        

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
    
}
