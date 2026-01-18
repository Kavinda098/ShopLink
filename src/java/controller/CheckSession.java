// File: controller/CheckSession.java
package controller;

import com.google.gson.JsonObject;
import hibernate.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.google.gson.Gson;

@WebServlet(name = "CheckSession", urlPatterns = {"/CheckSession"})
public class CheckSession extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false); // don't create new session
        JsonObject json = new JsonObject();
        json.addProperty("loggedIn", false);

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            json.addProperty("loggedIn", true);
            json.addProperty("firstName", user.getFirst_name());
            json.addProperty("lastName", user.getLast_name());
            json.addProperty("userStatus", user.getStatus().getStatus());
            json.addProperty("userType", "User Account");
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }
}
