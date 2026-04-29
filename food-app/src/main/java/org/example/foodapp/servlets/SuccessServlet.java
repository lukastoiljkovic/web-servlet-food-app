package org.example.foodapp.servlets;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;

@WebServlet(name = "successServlet", urlPatterns = {"/order/success", "/order/success/"})
public class SuccessServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='sr'><head><meta charset='UTF-8'><title>Uspeh</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; text-align: center; }");
        out.println("h1 { color: #43a047; }");
        out.println("</style></head><body>");
        out.println("<h1>Porudžbina je uspešno potvrđena!</h1>");
        out.println("<p>Hvala Vam na porudžbini. Vidimo se sledeće nedelje!</p>");
        out.println("</body></html>");
    }
}