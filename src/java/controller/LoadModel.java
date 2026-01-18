package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.Model;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadModel", urlPatterns = {"/LoadModel"})
public class LoadModel extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        Gson gson = new Gson();

     
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        //Search nodel
        Criteria C1 = session.createCriteria(Model.class);
        //   C1.add(Restrictions.eq("brand_id", brand_id));
        List<Model> ModelList = C1.list();

        String responseCity = gson.toJson(ModelList);
        response.setContentType("application/json");
        response.getWriter().write(responseCity);
        session.close();

    }

}
