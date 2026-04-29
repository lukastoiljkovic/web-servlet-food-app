package org.example.foodapp.servlets;

import org.example.foodapp.AppData;
import org.example.foodapp.model.Menu;
import org.example.foodapp.model.FoodItem;
import org.example.foodapp.model.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@WebServlet(name = "orderServlet", urlPatterns = {"/order", "/order/"})
public class OrderServlet extends HttpServlet {

    private AppData appData;

    private static final String[] DAYS = {"ponedeljak", "utorak", "sreda", "cetvrtak", "petak"};
    private static final String[] DAY_LABELS = {"Ponedeljak", "Utorak", "Sreda", "Četvrtak", "Petak"};

    @Override
    public void init() throws ServletException {
        List<Menu> menus = new ArrayList<>();

        for (int i = 0; i < DAYS.length; i++) {
            String day = DAYS[i];
            String label = DAY_LABELS[i];
            List<FoodItem> items = loadItemsFromFile(day + ".txt");
            menus.add(new Menu(label, items));
        }

        String password = "admin";
        appData = new AppData(menus, password);

        getServletContext().setAttribute("appData", appData);

        System.out.println("OrderServlet initialized. Password: " + password);
    }

    private List<FoodItem> loadItemsFromFile(String filename) {
        List<FoodItem> items = new ArrayList<>();
        InputStream is = getServletContext().getResourceAsStream("/WEB-INF/" + filename);
        if (is == null) {
            System.err.println("File not found: " + filename);
            return items;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    items.add(new FoodItem(line));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession();
        Order existingOrder = (Order) session.getAttribute("order");
        Long clearedTime = (Long) getServletContext().getAttribute("ordersCleared");
        Long orderTime = (Long) session.getAttribute("orderTime");

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        // ako je clearovano
        if (existingOrder != null && clearedTime != null && orderTime != null && clearedTime > orderTime) {
            session.removeAttribute("order");
            session.removeAttribute("orderTime");
            existingOrder = null;
        }

        // ako je vec narucio
        if (existingOrder != null) {
            printAlreadyOrderedPage(out, existingOrder);
        } else {
            printOrderForm(out);
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        session.setAttribute("orderTime", System.currentTimeMillis());

        // ako je vec narucio
        if (session.getAttribute("order") != null) {
            response.sendRedirect("/order");
            return;
        }

        List<Menu> menus = appData.getMenus();

        // obavezna polja
        for (Menu menu : menus) {
            String param = request.getParameter(menu.getDay());
            if (param == null || param.trim().isEmpty()) {
                response.setContentType("text/html; charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.println("<html><body>");
                out.println("<h2 style='color:red'>Sva polja su obavezna! Molimo odaberite jelo za svaki dan.</h2>");
                out.println("<a href='/order'>Nazad na formu</a>");
                out.println("</body></html>");
                return;
            }
        }

        Order order = new Order();
        synchronized (appData) {
            for (Menu menu : menus) {
                String chosenFood = request.getParameter(menu.getDay());
                order.addChoice(menu.getDay(), chosenFood);

                FoodItem item = appData.findItem(menu.getDay(), chosenFood);
                if (item != null) {
                    item.incrementCount();
                }
            }
        }

        session.setAttribute("order", order);
        response.sendRedirect("/order/success");
    }

    private void printOrderForm(PrintWriter out) {
        List<Menu> menus = appData.getMenus();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='sr'><head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Choose your food</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; }");
        out.println("h1 { text-align: center; }");
        out.println("h2 { text-align: center; font-size: 1.1em; }");
        out.println(".day-block { margin-bottom: 20px; }");
        out.println(".day-block label { font-weight: bold; display: block; margin-bottom: 5px; }");
        out.println("select { width: 100%; padding: 8px; font-size: 1em; }");
        out.println("button { display: block; margin: 20px auto 0 auto; padding: 10px 30px;");
        out.println("  background-color: #e53935; color: white; border: none; border-radius: 4px;");
        out.println("  font-size: 1em; cursor: pointer; }");
        out.println("</style></head><body>");

        out.println("<h1>Choose your food</h1>");
        out.println("<h2>Odaberite vaš ručak:</h2>");
        out.println("<form method='POST' action='/order'>");

        for (Menu menu : menus) {
            out.println("<div class='day-block'>");
            out.println("<label>" + menu.getDay() + "</label>");
            out.println("<select name='" + menu.getDay() + "' required>");
            out.println("<option value='' disabled selected>-- Odaberite jelo --</option>");
            for (FoodItem item : menu.getItems()) {
                out.println("<option value='" + escapeHtml(item.getName()) + "'>"
                        + escapeHtml(item.getName()) + "</option>");
            }
            out.println("</select>");
            out.println("</div>");
        }

        out.println("<button type='submit'>Potvrdite unos</button>");
        out.println("</form></body></html>");
    }

    private void printAlreadyOrderedPage(PrintWriter out, Order order) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='sr'><head>");
        out.println("<meta charset='UTF-8'><title>Porudžbina</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; }");
        out.println("table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
        out.println("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        out.println("th { background-color: #f2f2f2; }");
        out.println("</style></head><body>");
        out.println("<h2 style='color:#e53935'>Već ste napravili porudžbinu!</h2>");
        out.println("<p>Vaša odabrana jela:</p>");
        out.println("<table>");
        out.println("<tr><th>Dan</th><th>Jelo</th></tr>");
        for (Map.Entry<String, String> entry : order.getChoices().entrySet()) {
            out.println("<tr><td>" + escapeHtml(entry.getKey()) + "</td><td>"
                    + escapeHtml(entry.getValue()) + "</td></tr>");
        }
        out.println("</table>");
        out.println("</body></html>");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}