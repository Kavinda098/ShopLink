/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author kavib
 */
@WebServlet(name = "SellerRegister", urlPatterns = {"/SellerRegister"})
public class SellerRegister extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      String shopName = request.getParameter("shopName");
      String businessAddress = request.getParameter("businessAddress");
      String businessNumber = request.getParameter("businessNumber");
      String bank = request.getParameter("bank");
      String business_regNo = request.getParameter("business_regNo");
      
        System.out.println(shopName);
        System.out.println(businessAddress);
        System.out.println(businessNumber);
        System.out.println(bank);
        System.out.println(business_regNo);
    }

   
}
