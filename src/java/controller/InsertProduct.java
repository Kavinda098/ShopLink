package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Catergory;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Product;
import hibernate.Quality;
import hibernate.Status;
import hibernate.User;
import hibernate.storage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@MultipartConfig
@WebServlet(name = "InsertProduct", urlPatterns = {"/InsertProduct"})
public class InsertProduct extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("done");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        String brand = request.getParameter("brand");
        String catergory = request.getParameter("catergory");
        System.out.println(catergory);
        String model = request.getParameter("modelSelecter");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String storage = request.getParameter("storage");
        String color = request.getParameter("color");
        String condition = request.getParameter("condition");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");
        responseObject.addProperty("status", false);
        User user = (User) request.getSession().getAttribute("user");

        //img 
        Part img1 = request.getPart("img1");
        Part img2 = request.getPart("img2");
        Part img3 = request.getPart("img3");
        //img
        if (user == null) {
            responseObject.addProperty("message", "User Not Found!Please Signin");

        } else {
            if (Integer.parseInt(catergory) == 0) {
                responseObject.addProperty("message", "Please Select Catergory");
            } else if (!Util.isInteger(catergory)) {
                responseObject.addProperty("message", "Not valid Catergory");
            } else if (Integer.parseInt(brand) == 0) {
                responseObject.addProperty("message", "Please Select Brand");
            } else if (!Util.isInteger(brand)) {
                responseObject.addProperty("message", "Not Valid Brand");

            } else if (Integer.parseInt(model) == 0) {
                responseObject.addProperty("message", "Please Select Model");
            } else if (!Util.isInteger(model)) {
                responseObject.addProperty("message", "Not Valid Model");
            } else if (title.isEmpty()) {
                responseObject.addProperty("message", "Title is Empty");
            } else if (description.isEmpty()) {
                responseObject.addProperty("message", "Description is Empty");
            } else if (Integer.parseInt(storage) == 0) {
                responseObject.addProperty("message", "Do you product have any storage Please select storage. your product has not storage please select not storage product");

            } else if (!Util.isInteger(storage)) {
                responseObject.addProperty("message", "Not Valid Storage");
            } else if (Integer.parseInt(color) == 0) {
                responseObject.addProperty("message", "Color is Empty");

            } else if (!Util.isInteger(color)) {
                responseObject.addProperty("message", "Not Valid Color");
            } else if (Integer.parseInt(condition) == 0) {
                responseObject.addProperty("message", "Condition is Empty");

            } else if (!Util.isInteger(condition)) {
                responseObject.addProperty("message", "Not Valid Condiotion");

            } else if (price.isEmpty()) {
                responseObject.addProperty("message", "Please Enter Price");

            } else if (!Util.isDouble(price)) {
                responseObject.addProperty("message", "Not valid price ");

            } else if (Double.parseDouble(price) < 0) {
                responseObject.addProperty("message", "Please Enter valid Price in uppert to 0 ");

            } else if (qty.isEmpty()) {
                responseObject.addProperty("message", "Please Enter Quantity");

            } else if (!Util.isDouble(qty)) {
                responseObject.addProperty("message", "Not valid Quantity ");

            } else if (Double.parseDouble(qty) < 0) {
                responseObject.addProperty("message", "Please Enter valid Quantity in uppert to 0 ");

            } else if (img1 == null || img1.getSize() == 0 || img1.getSubmittedFileName().isEmpty()) {
                responseObject.addProperty("message", "Please Select Image 1 ");

            } else if (img2 == null || img2.getSize() == 0 || img2.getSubmittedFileName().isEmpty()) {
                responseObject.addProperty("message", "Please Select Image 2 ");

            } else if (img3 == null || img3.getSize() == 0 || img3.getSubmittedFileName().isEmpty()) {
                responseObject.addProperty("message", "Please Select Image 3 ");
            } else {

                int user_id = user.getId();
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session ses = sf.openSession();
                Catergory catergory_id = (Catergory) ses.get(Catergory.class, Integer.valueOf(catergory));
                Brand brand_id = (Brand) ses.get(Brand.class, Integer.valueOf(brand));
                Model model_id = (Model) ses.get(Model.class, Integer.valueOf(model));
                storage storage_id = (storage) ses.get(storage.class, Integer.valueOf(storage));
                Quality condition_id = (Quality) ses.get(Quality.class, Integer.valueOf(condition));
                Color color_id = (Color) ses.get(Color.class, Integer.valueOf(color));
                User user_id1 = (User) ses.get(User.class, user_id);
                Status status_id = (Status) ses.get(Status.class, 1);

                Product p = new Product();
                p.setTitle(title);
                p.setDescription(description);
                p.setPrice(Double.parseDouble(price));
                p.setQty(Integer.parseInt(qty));
                p.setModel(model_id);
                p.setQuality(condition_id);
                p.setColor(color_id);
                p.setStatus(status_id);
                p.setUser(user_id1);
                p.setCatergory(catergory_id);
                p.setStorage(storage_id);

                int id = (int) ses.save(p);
                System.out.println(id);
                ses.beginTransaction().commit();
                ses.close();
//     //image uploading
                String appPath = getServletContext().getRealPath(""); //Full path of the Web Pages folder

                String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "product-images");

                File productFolder = new File(newPath, String.valueOf(id));
                productFolder.mkdir();

                File file1 = new File(productFolder, "image1.png");
                Files.copy(img1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                File file2 = new File(productFolder, "image2.png");
                Files.copy(img2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                File file3 = new File(productFolder, "image3.png");
                Files.copy(img3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
                //image uploading

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Product Added Succesfull");

            }

        }

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        User user = (User) request.getSession().getAttribute("user");
        int user_id = user.getId();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session ses = sf.openSession();

        Criteria c1 = ses.createCriteria(Product.class);
        c1.add(Restrictions.eq("user", user));

        List<Product> productList = c1.list();
        responseObject.add("productListData", gson.toJsonTree(productList));

        String responseProductList = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseProductList);
    }

}
