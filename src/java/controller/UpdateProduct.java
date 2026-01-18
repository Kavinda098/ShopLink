package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/UpdateProduct")
public class UpdateProduct extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        JsonObject responseJson = new JsonObject();

    


        try {
            JsonObject json = gson.fromJson(req.getReader(), JsonObject.class);

             if (json == null) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Invalid JSON data.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            if (!json.has("id") || !json.has("colorId") || !json.has("storageId") || !json.has("qty") || !json.has("price")) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Missing one or more required fields.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            String idStr = json.get("id").getAsString();
            String colorIdStr = json.get("colorId").getAsString();
            String storageIdStr = json.get("storageId").getAsString();
            String qtyStr = json.get("qty").getAsString();
            String priceStr = json.get("price").getAsString();

            if (idStr.isEmpty() || colorIdStr.isEmpty() || storageIdStr.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Fields cannot be empty.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            int id, colorId, storageId, qty;
            double price;

            try {
                id = Integer.parseInt(idStr);
                colorId = Integer.parseInt(colorIdStr);
                storageId = Integer.parseInt(storageIdStr);
                qty = Integer.parseInt(qtyStr);
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException nfe) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Quantity, price, color ID, storage ID, and product ID must be valid numbers.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            if (id <= 0 || colorId <= 0 || storageId <= 0) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "IDs must be positive numbers.");
                resp.getWriter().print(responseJson.toString());
                return;
            }
            if (qty < 0) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Quantity cannot be negative.");
                resp.getWriter().print(responseJson.toString());
                return;
            }
            if (price < 0) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Price cannot be negative.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();
            Transaction tx = session.beginTransaction();

            Product product = (Product) session.get(Product.class, id);
            if (product == null) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Product not found.");
                resp.getWriter().print(responseJson.toString());
                tx.rollback();
                session.close();
                return;
            }

            hibernate.Color color = (hibernate.Color) session.get(hibernate.Color.class, colorId);
            hibernate.storage storage = (hibernate.storage) session.get(hibernate.storage.class, storageId);

            if (color == null) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Invalid color ID.");
                resp.getWriter().print(responseJson.toString());
                tx.rollback();
                session.close();
                return;
            }
            if (storage == null) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Invalid storage ID.");
                resp.getWriter().print(responseJson.toString());
                tx.rollback();
                session.close();
                return;
            }

            // Update product
            product.setColor(color);
            product.setStorage(storage);
            product.setQty(qty);
            product.setPrice(price);

            session.update(product);

            tx.commit();
            session.close();

            responseJson.addProperty("status", "success");
            responseJson.addProperty("message", "Product updated successfully.");
            resp.getWriter().print(responseJson.toString());

        } catch (Exception e) {
            e.printStackTrace();
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Internal server error.");
            resp.getWriter().print(responseJson.toString());
        }
    }
}
