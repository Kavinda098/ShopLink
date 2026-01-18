package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet(name = "CartDelete", urlPatterns = {"/CartDelete"})
public class CartDelete extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Gson gson = new Gson();

        JsonObject jsonResponse = new JsonObject();

        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("user") == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "User not logged in.");
            response.getWriter().write(jsonResponse.toString());
            return;
        }

        try {
//            int cartId = Integer.parseInt(request.getParameter("cart_id"));
            JsonObject jsoncart = gson.fromJson(request.getReader(), JsonObject.class);
            int cartId = jsoncart.get("cartId").getAsInt();
            User loggedUser = (User) httpSession.getAttribute("user");

            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();

            // Load cart by ID
            Cart cartItem = (Cart) session.get(Cart.class, cartId);

            if (cartItem != null && cartItem.getUser().getId() == loggedUser.getId()) {
                session.delete(cartItem);
                tx.commit();
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Item removed from cart.");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Item not found or unauthorized.");
            }

            session.close();
        } catch (Exception e) {
            e.printStackTrace();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error deleting cart item.");
        }

        response.getWriter().write(jsonResponse.toString());
    }
}
