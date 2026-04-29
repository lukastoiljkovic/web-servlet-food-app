package org.example.foodapp.servlets;

import org.example.foodapp.AppData;
import org.example.foodapp.model.Menu;
import org.example.foodapp.model.FoodItem;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;

@WebServlet(name = "adminServlet", urlPatterns = {"/odabrana-jela", "/odabrana-jela/"})
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        AppData appData = (AppData) getServletContext().getAttribute("appData");

        String lozinka = request.getParameter("lozinka");
        if (lozinka == null || !lozinka.equals(appData.getPassword())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<html><body><h2 style='color:red'>Pogresna lozinka!</h2></body></html>");
            return;
        }

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        printAdminPage(out, appData, lozinka);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        AppData appData = (AppData) getServletContext().getAttribute("appData");

        String lozinka = request.getParameter("lozinka");
        if (lozinka == null || !lozinka.equals(appData.getPassword())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        appData.resetCounts();
        getServletContext().setAttribute("ordersCleared", System.currentTimeMillis());

        response.sendRedirect("/odabrana-jela?lozinka=" + lozinka);
    }

    private void printAdminPage(PrintWriter out, AppData appData, String lozinka) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='sr'><head>");
        out.println("<meta charset='UTF-8'><title>Odabrana jela</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; max-width: 700px; margin: 40px auto; }");
        out.println("h1 { text-align: center; }");
        out.println("h2 { margin-top: 30px; }");
        out.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
        out.println("th, td { border: 1px solid #ddd; padding: 10px; }");
        out.println("th { background-color: #f9f9f9; text-align: left; }");
        out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
        out.println(".clear-btn { float: right; margin-top: -10px; padding: 8px 20px;");
        out.println("  background-color: #e53935; color: white; border: none;");
        out.println("  border-radius: 4px; cursor: pointer; font-size: 1em; }");
        out.println("</style></head><body>");

        out.println("<h1>Odabrana jela</h1>");

        out.println("<form method='POST' action='/odabrana-jela'>");
        out.println("<input type='hidden' name='lozinka' value='" + escapeHtml(lozinka) + "'/>");
        out.println("<button class='clear-btn' type='submit'>Očisti</button>");
        out.println("</form>");

        for (Menu menu : appData.getMenus()) {
            out.println("<h2>" + menu.getDay() + "</h2>");
            out.println("<table>");
            out.println("<tr><th>#</th><th>Jelo</th><th>Količina</th></tr>");
            int i = 1;
            for (FoodItem item : menu.getItems()) {
                out.println("<tr><td>" + i++ + "</td><td>" + escapeHtml(item.getName())
                        + "</td><td>" + item.getCount() + "</td></tr>");
            }
            out.println("</table>");
        }

        out.println("</body></html>");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}