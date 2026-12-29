<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Java Web CI Demo | Calculator</title>
  <link rel="stylesheet" href="style.css">
</head>
<body>
  <main class="layout">
    <header>
      <p class="brand">Java Web CI Demo</p>
      <h1>Integer calculator</h1>
      <p>Run a simple Java calculation through a Jakarta Servlet. This small app demonstrates the request, test and build workflow.</p>
    </header>
    <section class="card" aria-label="Calculator">
      <form action="calculator" method="post">
        <div class="fields">
          <div>
            <label for="first">First number</label>
            <input type="number" id="first" name="first" min="-2147483648" max="2147483647" step="1" required>
          </div>
          <div>
            <label for="second">Second number</label>
            <input type="number" id="second" name="second" min="-2147483648" max="2147483647" step="1" required>
          </div>
        </div>
        <label for="operation">Operation</label>
        <select id="operation" name="operation" required>
          <option value="add">Add (+)</option>
          <option value="subtract">Subtract (−)</option>
          <option value="multiply">Multiply (×)</option>
        </select>
        <button type="submit">Calculate</button>
      </form>
      <%-- Only server-generated integers or fixed error strings are rendered. --%>
      <% if (request.getAttribute("result") != null) { %>
        <div class="result" role="status"><p>Result</p><strong id="result"><%= request.getAttribute("result") %></strong></div>
      <% } else if (request.getAttribute("error") != null) { %>
        <div class="error" role="alert"><%= request.getAttribute("error") %></div>
      <% } %>
    </section>
    <footer>Java 17 · Jakarta Servlet · Maven WAR · Jenkins-ready</footer>
  </main>
</body>
</html>
