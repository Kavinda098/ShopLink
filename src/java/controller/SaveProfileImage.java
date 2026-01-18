
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@MultipartConfig
@WebServlet(name = "SaveProfileImage", urlPatterns = {"/SaveProfileImage"})
public class SaveProfileImage extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        int user_id = user.getId();
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        responseObject.addProperty("user_id", user_id);
        if(user == null){
        responseObject.addProperty("message","Please Signing First");
        }else{
         Part part1 = request. getPart("profileImg");
        
        String appPath  = getServletContext().getRealPath("");
        
        String newPath = appPath.replace("build"+File.separator+"web", "web"+File.separator+"Profile-images");
        
        File profileImagesFolder = new File(newPath,String.valueOf(user_id));
        profileImagesFolder.mkdir();
        File file = new File(profileImagesFolder,"profileImages.png");
        Files.copy(part1.getInputStream(), file.toPath(),StandardCopyOption.REPLACE_EXISTING);
        responseObject.addProperty("status", true);
        responseObject.addProperty("message", "Profile Image Updated Sucessful");
        
        }
       
        
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
        
        
    }

}
