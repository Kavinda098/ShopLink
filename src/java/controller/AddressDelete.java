
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import org.hibernate.SessionFactory;


@WebServlet(name = "AddressDelete", urlPatterns = {"/AddressDelete"})
public class AddressDelete extends HttpServlet {
 @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        try {
            // Check if user is logged in
            User user = (User) request.getSession().getAttribute("user");
            if (user == null) {
                responseObject.addProperty("message", "Please log in first.");
            } else {
                String idParam = request.getParameter("id");
                if (idParam == null || idParam.isEmpty()) {
                    responseObject.addProperty("message", "Invalid address ID.");
                } else {
                    int addressId = Integer.parseInt(idParam);

                    SessionFactory sf = HibernateUtil.getSessionFactory();
                    Session ses = sf.openSession();

                    Address address = (Address) ses.get(Address.class, addressId);

                    if (address == null) {
                        responseObject.addProperty("message", "Address not found.");
                    } else if (address.getUser().getId() != user.getId()) {
                        responseObject.addProperty("message", "You are not authorized to delete this address.");
                    } else {
                        ses.beginTransaction();
                        ses.delete(address);
                        ses.getTransaction().commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Address deleted successfully.");
                    }
                    ses.close();
                }
            }
        } catch (Exception e) {
            responseObject.addProperty("message", "Error: ");
        }

        String responseJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseJson);
    }
  
}
