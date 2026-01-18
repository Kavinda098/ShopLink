package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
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

@WebServlet(name = "MyAccount", urlPatterns = {"/MyAccount"})
public class MyAccount extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");

            String firstName = user.getFirst_name();
            String lastName = user.getLast_name();
            String email = user.getEmail();
            int userId = user.getId();
            String since = new SimpleDateFormat("MMM yyyy").format(user.getCreated_at());

            JsonObject responseObject = new JsonObject();

            responseObject.addProperty("firstName", firstName);
            responseObject.addProperty("lastName", lastName);
            responseObject.addProperty("email", email);
            responseObject.addProperty("since", since);
            responseObject.addProperty("userId", userId);

            Gson gson = new Gson();
            String resposneText = gson.toJson(responseObject);
            response.setContentType("application/json");
            response.getWriter().write(resposneText);

        } else {

        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject userData = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = userData.get("firstName").getAsString();
        String lastName = userData.get("lastName").getAsString();
        String currentPassword = userData.get("currentPassword").getAsString();
        String newPassword = userData.get("newPassword").getAsString();
        String confirmPassword = userData.get("confirmPassword").getAsString();

        System.out.println(currentPassword);

        //create session and gey user object
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        //create sessionFactory
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session ses = sessionFactory.openSession();

        //create response object
        JsonObject responseObject = new JsonObject();

        //search user by email
        Criteria criteria1 = ses.createCriteria(User.class);
        criteria1.add(Restrictions.eq("email", user.getEmail()));

        //Update user database 
        if (criteria1.list() != null) {
            User dbuser = (User) criteria1.list().get(0);
            if (!firstName.isEmpty()) {
                //First name update in database

                dbuser.setFirst_name(firstName);

            } else {
                responseObject.addProperty("status", 1);
                responseObject.addProperty("message", "first name is Empty");

            }

            if (!lastName.isEmpty()) {
                //Last name update in database

                dbuser.setLast_name(lastName);

            } else {
                responseObject.addProperty("status", 1);
                responseObject.addProperty("message", "Last name is Empty");

            }

            if (!currentPassword.isEmpty()) {

                Criteria criteria2 = ses.createCriteria(User.class);
                criteria2.add(Restrictions.eq("password", currentPassword));

                if (user.getPassword().equals(currentPassword)) {

                    if (newPassword.isEmpty()) {
                        responseObject.addProperty("status", 2);
                        responseObject.addProperty("message", "New Password is Empty");

                    } else if (!Util.isPasswordValid(newPassword)) {
                        responseObject.addProperty("status", 2);
                        responseObject.addProperty("message", "Please Enter Valid Password!Password should be Upercase,lowercase,number and special caracter");
                    } else if (confirmPassword.isEmpty()) {
                        responseObject.addProperty("status", 2);
                        responseObject.addProperty("message", "Confirm Password is Empty");
                    } else if (!Util.isPasswordValid(currentPassword)) {
                        responseObject.addProperty("status", 2);
                        responseObject.addProperty("message", "Please Enter Valid Password!Password should be Upercase,lowercase,number and special caracter");

                    } else {

                        if (newPassword.equals(confirmPassword)) {
//password update in database

                            dbuser.setPassword(newPassword);

                        } else {
                            responseObject.addProperty("status", 2);
                            responseObject.addProperty("message", "New passoword and Confirm password does not be match");

                        }

                    }
                } else {
  responseObject.addProperty("status", 2);
                    responseObject.addProperty("message", "Current Password is Invalid");
                }

            }
            //search current password
            session.setAttribute("user", dbuser);
            ses.merge(dbuser);
            ses.beginTransaction().commit();

        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
