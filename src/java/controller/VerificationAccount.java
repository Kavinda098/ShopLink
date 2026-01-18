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
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "VerificationAccount", urlPatterns = {"/VerificationAccount"})
public class VerificationAccount extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("ok");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        HttpSession session = request.getSession(false);

        if (session.getAttribute("email") == null) {
            responseObject.addProperty("message", "1");
        } else {
            String email = session.getAttribute("email").toString();

            JsonObject verification = gson.fromJson(request.getReader(), JsonObject.class);
            String verification_code = verification.get("verifycode").getAsString();

            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            Session hiberanetSession = sessionFactory.openSession();

            Criteria criteria = hiberanetSession.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));
            criteria.add(Restrictions.eq("verification_code", verification_code));

            if (criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Invalid Verification code");
            } else {
                User user = (User) criteria.list().get(0);
                user.setVerification_code("verified");
                hiberanetSession.update(user);
                hiberanetSession.beginTransaction().commit();
                

                //store session
                session.setAttribute("user", user);

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Verification successful");
                String Sessionemail = session.getAttribute("user").toString();
                
                User user1 = (User) session.getAttribute("user");
                responseObject.addProperty("firstName", user1.getFirst_name());
                responseObject.addProperty("lastName", user1.getLast_name());
                responseObject.addProperty("UserType", "User Account");
                
                hiberanetSession.close();
                
            }
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
