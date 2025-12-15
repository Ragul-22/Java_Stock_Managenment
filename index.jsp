<%@ page import="model.Stock" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Simple Stock Management</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #f2f2f2; }
        form { margin: 10px 0; }
        input, button { margin: 5px; padding: 5px; }
    </style>
</head>
<body>
    <h1>Stock Management System</h1>
    
    <h2>Add New Stock</h2>
    <form method="post" action="stocks">
        <input type="hidden" name="action" value="add" />
        <label>Name: <input type="text" name="name" required /></label><br>
        <label>Quantity: <input type="number" name="quantity" required /></label><br>
        <label>Price: <input type="number" step="0.01" name="price" required /></label><br>
        <button type="submit">Add Stock</button>
    </form>
    
    <h2>Current Stock Inventory</h2>
    <table>
        <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Quantity</th>
            <th>Price ($)</th>
            <th>Total Value ($)</th>
            <th>Action</th>
        </tr>
        <%
            List<Stock> stocks = (List<Stock>)request.getAttribute("stocks");
            if (stocks != null && !stocks.isEmpty()) {
                double totalInventoryValue = 0;
                for (Stock stock : stocks) {
                    double totalValue = stock.getQuantity() * stock.getPrice();
                    totalInventoryValue += totalValue;
        %>
        <tr>
            <td><%= stock.getId() %></td>
            <td><%= stock.getName() %></td>
            <td><%= stock.getQuantity() %></td>
            <td>$<%= String.format("%.2f", stock.getPrice()) %></td>
            <td>$<%= String.format("%.2f", totalValue) %></td>
            <td>
                <form method="post" action="stocks" style="display:inline;">
                    <input type="hidden" name="action" value="remove" />
                    <input type="hidden" name="id" value="<%= stock.getId() %>" />
                    <button type="submit" onclick="return confirm('Are you sure you want to remove this item?')">Remove</button>
                </form>
            </td>
        </tr>
        <%
                }
        %>
        <tr style="background-color: #f9f9f9; font-weight: bold;">
            <td colspan="4">Total Inventory Value:</td>
            <td>$<%= String.format("%.2f", totalInventoryValue) %></td>
            <td></td>
        </tr>
        <%
            } else {
        %>
        <tr>
            <td colspan="6" style="text-align: center; font-style: italic;">No stocks available. Add some stocks to get started!</td>
        </tr>
        <%
            }
        %>
    </table>
</body>
</html>