package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Catergory;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Quality;
import hibernate.storage;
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

@WebServlet(name = "LoadProductData", urlPatterns = {"/LoadProductData"})
public class LoadProductData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session hibernateSession = sessionFactory.openSession();

        JsonObject responseObject = new JsonObject();
        Gson gson = new Gson();
        responseObject.addProperty("status", false);

        //get brands
        Criteria brandCriteria = hibernateSession.createCriteria(Brand.class);
        List<Brand> brandList = brandCriteria.list();
        //get brands

        //get models
        Criteria modelCriteria = hibernateSession.createCriteria(Model.class);
        List<Model> modelList = modelCriteria.list();
        //get models

        //get storages
        Criteria storageCriteria = hibernateSession.createCriteria(storage.class);
        List<storage> storageList = storageCriteria.list();
        //get storages

        // get colors
        Criteria colorCriteria = hibernateSession.createCriteria(Color.class);
        List<Color> colorList = colorCriteria.list();
        // get colors
        
        // get storage
        Criteria catergoryCriteria = hibernateSession.createCriteria(Catergory.class);
        List<Catergory> catergoryList = catergoryCriteria.list();
        // get storage

        //get qualities
        Criteria qualityCriteria = hibernateSession.createCriteria(Quality.class);
        List<Quality> qualityList = qualityCriteria.list();
        //get qualities

        hibernateSession.close();

        // this is the way to add a list as a value of JsonObject - convert java list into a javascript tree
        // java list --> javascript tree
        responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("modelList", gson.toJsonTree(modelList));
        responseObject.add("qualityList", gson.toJsonTree(qualityList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("storageList", gson.toJsonTree(storageList));
        responseObject.add("catergoryList", gson.toJsonTree(catergoryList));

        System.out.println("awa");

        responseObject.addProperty("status", true); // also can be handled by try-catch

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));

    }

}
