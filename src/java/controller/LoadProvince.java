package controller;

import com.google.gson.Gson;
import hibernate.HibernateUtil;
import hibernate.Province;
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

@WebServlet(name = "LoadProvince", urlPatterns = {"/LoadProvince"})
public class LoadProvince extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        //Search Province
        Criteria C2 = session.createCriteria(Province.class);
        List<Province> ProvinceList = C2.list();

        Gson gson = new Gson();
        String responseProvince = gson.toJson(ProvinceList);
        response.setContentType("application/json");
        response.getWriter().write(responseProvince);
        session.close();

    }

}
