package servlet;

import model.StockManager;
import model.Stock;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;   
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/stocks")
public class StockServlet extends HttpServlet {
    private StockManager manager = new StockManager();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("stocks", manager.getStocks());
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("add".equals(action)) {
            String name = req.getParameter("name");
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            double price = Double.parseDouble(req.getParameter("price"));
            manager.addStock(name, quantity, price);
        } else if ("remove".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            manager.removeStock(id);
        }
        resp.sendRedirect("stocks");
    }
}
