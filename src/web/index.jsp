<%@ page import="model.Stock" %>
<%@ page import="java.util.List" %>
<html>
<head>
    <title>Simple Stock Management</title>
</head>
<body>
    <h1>Stock Management System</h1>
    <form method="post" action="stocks">
        <input type="hidden" name="action" value="add" />
        Name: <input type="text" name="name" required />
        Quantity: <input type="number" name="quantity" required />
        Price: <input type="number" step="0.01" name="price" required />
        <button type="submit">Add Stock</button>
    </form>
    <h2>Stock List</h2>
    <table border="1">
        <tr><th>ID</th><th>Name</th><th>Quantity</th><th>Price</th><th>Action</th></tr>
        <%
            List<Stock> stocks = (List<Stock>)request.getAttribute("stocks");
            if (stocks != null) {
                for (Stock stock : stocks) {
        %>
        <tr>
            <td><%= stock.getId() %></td>
            <td><%= stock.getName() %></td>
            <td><%= stock.getQuantity() %></td>
            <td><%= stock.getPrice() %></td>
            <td>
                <form method="post" action="stocks" style="display:inline;">
                    <input type="hidden" name="action" value="remove" />
                    <input type="hidden" name="id" value="<%= stock.getId() %>" />
                    <button type="submit">Remove</button>
                </form>
            </td>
        </tr>
        <%
                }
            }
        %>
    </table>
</body>
</html>
