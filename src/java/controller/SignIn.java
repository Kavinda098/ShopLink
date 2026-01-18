package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject signInJson = gson.fromJson(request.getReader(), JsonObject.class);

        String email = signInJson.get("email").getAsString();
        String password = signInJson.get("password").getAsString();
        System.out.println(email);
        System.out.println(password);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (email.isEmpty()) {
            responseObject.addProperty("message1", "Email is Empty");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message1", "Please Enter Valid Email");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message2", "Password is Empty");

        } else {

            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            Session session = sessionFactory.openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));
            criteria.add(Restrictions.eq("password", password));

            if (criteria.list().isEmpty()) {
                responseObject.addProperty("message2", "No User Found, Please Try again");

            } else {
                //user found
                System.out.println("user");
                User user = (User) criteria.list().get(0);
                responseObject.addProperty("status", true); // login successful
                HttpSession httpSession = request.getSession();

                if (!user.getVerification_code().equalsIgnoreCase("verified")) {
                    // not verified. Need to redirect to the verification page

                    // set email to the session
                    httpSession.setAttribute("email", email);
                    // set email to the session

                    responseObject.addProperty("message", "1"); // not verified

                } else {
                      httpSession.setAttribute("user", user);
                      User user1 = (User) request.getSession().getAttribute("user");
                    responseObject.addProperty("firstName", user1.getFirst_name());
                    responseObject.addProperty("lastName", user1.getLast_name());
                    responseObject.addProperty("userStatus",user1.getStatus().getStatus());
                    responseObject.addProperty("UserType", "User Account");
                   
                    System.out.println("okkkkk1");
                    System.out.println(user1.getStatus().getStatus());
                    System.out.println("okkkkk2");
                    
                    responseObject.addProperty("message", "2"); // verified

                }

            }

        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }
}
