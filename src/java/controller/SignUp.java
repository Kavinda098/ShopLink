package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import hibernate.User;
import hibernate.UserStatus;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        System.out.println("okkkk");
        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = user.get("firstName").getAsString();
        String lastName = user.get("lastName").getAsString();
        String email = user.get("email").getAsString();
        String password = user.get("password").getAsString();
        String confirmPassword = user.get("confirmPassword").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message1", "First Name is Empty");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message2", "Last Name is Empty");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message3", "Email is Empty");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message3", "Please Enter Valid Email");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message4", "Password is Empty");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message4", "Password is not valid.Please Enter Updacase,Lovercase,Number and special Caracter");
        } else if (confirmPassword.isEmpty()) {
            responseObject.addProperty("message5", "Password is Empty");
        } else if (!Util.isPasswordValid(confirmPassword)) {
            responseObject.addProperty("message5", "Password is not valid.Please Enter Updacase,Lovercase,Number and special Caracter");
        } else if (!password.equals(confirmPassword)) {
            responseObject.addProperty("message5", "Passwords do not match");
        } else {

            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            Session session = sessionFactory.openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                System.out.println("Not ok");
                responseObject.addProperty("message6", "User Already exists");
            } else {
                UserStatus status = (UserStatus) session.get(UserStatus.class, 1);

                // Insert into database
                final User u = new User(); // mark as final
                u.setFirst_name(firstName);
                u.setLast_name(lastName);
                u.setEmail(email);
                u.setPassword(password);
                u.setStatus(status);
                final String verificationCode = Util.generateCode(); // mark as final
                u.setVerification_code(verificationCode);
                u.setCreated_at(new Date());

                session.save(u);
                session.beginTransaction().commit();

                // Email sending thread
                final String finalEmail = email; // create final copy for thread

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(finalEmail, "ShopLink - Verification code", "<!DOCTYPE html>\n"
                                + "<html>\n"
                                + "  <body style=\"font-family: Arial, sans-serif; background-color: #f9f9f9; margin: 0; padding: 0;\">\n"
                                + "    <table align=\"center\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width: 600px; margin: 20px auto; background-color: #ffffff; border: 1px solid #dddddd; border-radius: 8px;\">\n"
                                + "      <tr>\n"
                                + "        <td style=\"padding: 20px; text-align: center; background-color: #4CAF50; color: white; border-top-left-radius: 8px; border-top-right-radius: 8px;\">\n"
                                + "          <h2 style=\"margin: 0;\">Account Verification</h2>\n"
                                + "        </td>\n"
                                + "      </tr>\n"
                                + "      <tr>\n"
                                + "        <td style=\"padding: 30px;\">\n"
                                + "          <p style=\"font-size: 16px; color: #333333;\">Hi <strong>" + u.getFirst_name() + " " + u.getLast_name() + "</strong>,</p>\n"
                                + "          <p style=\"font-size: 16px; color: #333333;\">\n"
                                + "            Thank you for registering. Please use the verification code below to verify your account:\n"
                                + "          </p>\n"
                                + "          <div style=\"margin: 30px 0; text-align: center;\">\n"
                                + "            <span style=\"display: inline-block; background-color: #f0f0f0; padding: 15px 30px; font-size: 24px; font-weight: bold; letter-spacing: 3px; border-radius: 5px; color: #4CAF50;\">\n"
                                + verificationCode + "\n"
                                + "            </span>\n"
                                + "          </div>\n"
                                + "          <p style=\"font-size: 16px; color: #333333;\">\n"
                                + "            If you did not sign up for this account, you can safely ignore this email.\n"
                                + "          </p>\n"
                                + "          <p style=\"font-size: 16px; color: #333333;\">Best regards,<br><strong>Shop Link Team</strong></p>\n"
                                + "        </td>\n"
                                + "      </tr>\n"
                                + "      <tr>\n"
                                + "        <td style=\"padding: 15px; text-align: center; font-size: 12px; color: #777777; background-color: #f0f0f0; border-bottom-left-radius: 8px; border-bottom-right-radius: 8px;\">\n"
                                + "          &copy; 2025 Shop Link. All rights reserved.\n"
                                + "        </td>\n"
                                + "      </tr>\n"
                                + "    </table>\n"
                                + "  </body>\n"
                                + "</html>");
                    }
                }).start();

                // Set session email
                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);

                responseObject.addProperty("status", true);
                System.out.println(ses.getAttribute("email"));
                responseObject.addProperty("message6", "Registration success. Please check your mail for the verification code.");
            }
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
}
