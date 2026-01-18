
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;


@WebServlet(name = "GetUserProfile", urlPatterns = {"/GetUserProfile"})
public class GetUserProfile extends HttpServlet {

      private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);

        JsonObject responseJson = new JsonObject();

        if (session == null || session.getAttribute("user") == null) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "User not logged in");
            resp.getWriter().print(responseJson.toString());
            return;
        }

        User user = (User) session.getAttribute("user");

        JsonObject userJson = new JsonObject();
        userJson.addProperty("firstName", user.getFirst_name());
        userJson.addProperty("lastName", user.getLast_name());

        resp.getWriter().print(gson.toJson(userJson));
    }
}
