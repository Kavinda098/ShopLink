package controller;

import java.io.BufferedReader;
import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import hibernate.User;

@WebServlet(name = "UpdateAccount", urlPatterns = {"/UpdateAccount"})
public class UpdateAccount extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        JsonObject responseJson = new JsonObject();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "User not logged in.");
            resp.getWriter().print(responseJson.toString());
            return;
        }

        User user = (User) session.getAttribute("user");

    

        JsonObject jsonReq = gson.fromJson(req.getReader(), JsonObject.class);

        String firstName = jsonReq.has("firstName") ? jsonReq.get("firstName").getAsString().trim() : "";
        String lastName = jsonReq.has("lastName") ? jsonReq.get("lastName").getAsString().trim() : "";
        String currentPassword = jsonReq.has("currentPassword") ? jsonReq.get("currentPassword").getAsString() : "";
        String newPassword = jsonReq.has("newPassword") ? jsonReq.get("newPassword").getAsString() : "";
        String confirmPassword = jsonReq.has("confirmPassword") ? jsonReq.get("confirmPassword").getAsString() : "";

        if (firstName.isEmpty() || lastName.isEmpty()) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "First name and last name cannot be empty.");
            resp.getWriter().print(responseJson.toString());
            return;
        }

        // Password update logic
        if (!currentPassword.isEmpty()) {
            if (!currentPassword.equals(user.getPassword())) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Current password is incorrect.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "New password and confirm password are required when changing password.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "New password and confirm password do not match.");
                resp.getWriter().print(responseJson.toString());
                return;
            }

            user.setPassword(newPassword.trim());
        }

        // Update first and last name
        user.setFirst_name(firstName);
        user.setLast_name(lastName);

        try {
            SessionFactory sf = hibernate.HibernateUtil.getSessionFactory();
            Session sessionHb = sf.openSession();
            Transaction tx = sessionHb.beginTransaction();

            sessionHb.update(user);

            tx.commit();
            sessionHb.close();

            session.setAttribute("user", user);

            responseJson.addProperty("status", "success");
            responseJson.addProperty("message", "Profile updated successfully.");
        } catch (Exception ex) {
            ex.printStackTrace();
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Failed to update profile.");
        }

        resp.getWriter().print(responseJson.toString());
    }
}
