package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.*;

import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AdminSignin", urlPatterns = {"/AdminSignin"})
public class AdminSignin extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject admin = gson.fromJson(request.getReader(), JsonObject.class);

        String email = admin.get("email").getAsString();
        String password = admin.get("password").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        Criteria c1 = ses.createCriteria(User.class);
        c1.add(Restrictions.eq("email", email));
        c1.add(Restrictions.eq("password", password));
        List<User> userList = c1.list();

        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");

        if (userList.isEmpty()) {
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Invalid Credentials! Please check your email and password.");
        } else {
            User user = userList.get(0);

            // Check if user is admin (status ID = 2)
            if (user.getStatus() != null && user.getStatus().getId() == 2) {
                // Store user in session
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);

                // Return success
                responseObject.addProperty("status", true);
                responseObject.addProperty("redirect", "sellerdashboard.html");
            } else {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Access denied! You are not an admin.");
            }
        }

        // Send response
        PrintWriter out = response.getWriter();
        out.print(responseObject.toString());
        out.flush();

        ses.close(); // Close Hibernate session
    }
}
