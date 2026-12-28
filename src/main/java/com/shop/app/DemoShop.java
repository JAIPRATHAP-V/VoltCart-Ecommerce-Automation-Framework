package com.shop.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Self-contained demo shop (web UI + REST API). In-memory data; for testing only. */
public class DemoShop {
    static final class Product {
        int id; String name; int price; String description; int stock;
        Product(int id, String name, int price, String description, int stock) {
            this.id = id; this.name = name; this.price = price; this.description = description; this.stock = stock;
        }
        String json() {
            return "{\"id\":" + id + ",\"name\":\"" + jsonEsc(name) + "\",\"price\":" + price
                    + ",\"description\":\"" + jsonEsc(description) + "\",\"stock\":" + stock + "}";
        }
    }
    static final class Session {
        String email, orderId;
        final Map<Integer, Integer> cart = new LinkedHashMap<>();
    }

    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final Map<String, String> users = new HashMap<>();
    private final Map<String, Session> sessions = new HashMap<>();
    private int nextProductId = 5;
    private int nextOrder = 1001;
    private HttpServer server;

    public DemoShop() {
        add(new Product(1, "Wireless Mouse", 599, "2.4 GHz optical mouse", 25));
        add(new Product(2, "Mechanical Keyboard", 2499, "Backlit keyboard with blue switches", 10));
        add(new Product(3, "USB-C Hub", 1299, "6-in-1 hub with HDMI", 8));
        add(new Product(4, "HD Webcam", 1799, "1080p webcam with microphone", 0));
        users.put("demo@shop.test", "Demo@123");
    }

    private void add(Product p) { products.put(p.id, p); }

    /** Starts on the given port (0 = any free port) and returns the port in use. */
    public int start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::handle); // default executor handles requests one at a time
        server.start();
        return server.getAddress().getPort();
    }

    public void stop() { server.stop(0); }

    public static void main(String[] args) throws IOException {
        int port = new DemoShop().start(args.length > 0 ? Integer.parseInt(args[0]) : 8080);
        System.out.println("Demo shop running at http://127.0.0.1:" + port);
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            if (path.startsWith("/api/")) api(ex, path); else if (path.startsWith("/assets/")) asset(ex, path); else web(ex, path);
        } catch (IllegalArgumentException e) {
            send(ex, 400, "text/plain", "Bad request");
        } catch (RuntimeException e) {
            e.printStackTrace();
            send(ex, 500, "text/plain", "Server error");
        }
    }

    // ---------- REST API ----------
    private void api(HttpExchange ex, String path) throws IOException {
        Matcher m = Pattern.compile("/api/products(?:/(\\d+))?").matcher(path);
        if (!m.matches()) { json(ex, 404, error("Not found")); return; }
        String method = ex.getRequestMethod();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (m.group(1) == null) {
            if (method.equals("GET")) {
                StringJoiner out = new StringJoiner(",", "[", "]");
                search(params(ex.getRequestURI().getRawQuery()).getOrDefault("q", "")).forEach(p -> out.add(p.json()));
                json(ex, 200, out.toString());
            } else if (method.equals("POST")) {
                Product p = merge(new Product(nextProductId, null, -1, "", 0), body);
                if (p == null || p.name == null || p.price < 0) { json(ex, 400, error("name and a non-negative price are required")); return; }
                nextProductId++;
                add(p);
                ex.getResponseHeaders().set("Location", "/api/products/" + p.id);
                json(ex, 201, p.json());
            } else json(ex, 405, error("Method not allowed"));
            return;
        }
        Product old = products.get(Integer.parseInt(m.group(1)));
        if (old == null) { json(ex, 404, error("Product not found")); return; }
        switch (method) {
            case "GET": json(ex, 200, old.json()); break;
            case "PUT":
            case "PATCH": {
                Product base = method.equals("PUT") ? new Product(old.id, null, -1, "", 0)
                        : new Product(old.id, old.name, old.price, old.description, old.stock);
                Product p = merge(base, body);
                if (p == null || p.name == null || p.price < 0) { json(ex, 400, error("Invalid product")); return; }
                add(p);
                json(ex, 200, p.json());
                break;
            }
            case "DELETE": products.remove(old.id); ex.sendResponseHeaders(204, -1); ex.close(); break;
            default: json(ex, 405, error("Method not allowed"));
        }
    }

    /** Minimal parser for the flat JSON objects this API accepts; returns null if invalid. */
    private Product merge(Product p, String body) {
        String b = body.trim();
        if (!b.startsWith("{") || !b.endsWith("}")) return null;
        String name = field(b, "name"), desc = field(b, "description"), price = field(b, "price"), stock = field(b, "stock");
        if (name != null) p.name = name.isBlank() ? null : name;
        if (desc != null) p.description = desc;
        try {
            if (price != null) p.price = Integer.parseInt(price);
            if (stock != null) p.stock = Integer.parseInt(stock);
        } catch (NumberFormatException e) { return null; }
        return p.stock < 0 ? null : p;
    }

    private static String field(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(?:\"([^\"\\\\]*)\"|([^,}\\s]+))").matcher(json);
        return m.find() ? (m.group(1) != null ? m.group(1) : m.group(2)) : null;
    }

    private static String error(String msg) { return "{\"error\":\"" + msg + "\"}"; }
    private static String jsonEsc(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
    private void json(HttpExchange ex, int code, String body) throws IOException { send(ex, code, "application/json", body); }

    // ---------- Web UI ----------
    private void web(HttpExchange ex, String path) throws IOException {
        Session s = session(ex);
        boolean post = ex.getRequestMethod().equals("POST");
        Map<String, String> f = params(post ? new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
                : ex.getRequestURI().getRawQuery());
        switch (path) {
            case "/": home(ex, s); break;
            case "/products": productList(ex, s, f.getOrDefault("q", "")); break;
            case "/product": productPage(ex, s, f); break;
            case "/register": register(ex, s, f, post); break;
            case "/login": login(ex, s, f, post); break;
            case "/logout":
                if (post) { s.email = null; s.cart.clear(); s.orderId = null; }
                redirect(ex, "/login");
                break;
            case "/cart": cart(ex, s, f, post); break;
            case "/checkout": checkout(ex, s, f, post); break;
            case "/confirmation":
                if (s.orderId == null) redirect(ex, "/cart");
                else page(ex, s, "Order confirmed", "<p id='confirmation'>Thank you. Your order <span id='order-id'>" + s.orderId + "</span> is confirmed.</p>");
                break;
            default: send(ex, 404, "text/plain", "Not found");
        }
    }

    private void register(HttpExchange ex, Session s, Map<String, String> f, boolean post) throws IOException {
        String name = f.getOrDefault("name", "").trim(), email = f.getOrDefault("email", "").trim().toLowerCase(), pw = f.getOrDefault("password", "");
        String err = "";
        if (post) {
            if (name.isEmpty() || email.isEmpty() || pw.isEmpty()) err = "All fields are required";
            else if (!email.matches("[^@\\s]+@[^@\\s]+\\.[a-z]{2,}")) err = "Enter a valid email address";
            else if (pw.length() < 8) err = "Password must be at least 8 characters";
            else if (users.containsKey(email)) err = "Email is already registered";
            else { users.put(email, pw); redirect(ex, "/login?registered=1"); return; }
        }
        page(ex, s, "Register", "<div class='panel card'>" + msg(err) + "<form method='post' action='/register'>" + input("name", "Name", "text", name)
                + input("email", "Email", "text", email) + input("password", "Password", "password", "")
                + "<button id='register-button'>Register</button></form></div>");
    }

    private void login(HttpExchange ex, Session s, Map<String, String> f, boolean post) throws IOException {
        String err = "";
        if (post) {
            String email = f.getOrDefault("email", "").trim().toLowerCase(), pw = f.getOrDefault("password", "");
            if (email.isEmpty() || pw.isEmpty()) err = "Email and password are required";
            else if (!pw.equals(users.get(email))) err = "Invalid email or password";
            else { s.email = email; redirect(ex, "/products"); return; }
        }
        String ok = f.containsKey("registered") ? "<p id='success'>Registration successful. Please log in.</p>" : "";
        page(ex, s, "Login", "<div class='panel card'>" + ok + msg(err) + "<form method='post' action='/login'>" + input("email", "Email", "text", "")
                + input("password", "Password", "password", "") + "<button id='login-button'>Log in</button></form><p>New here? <a href='/register'>Create an account</a></p></div>");
    }

    /** Serves bundled CSS and images; the pattern blocks path traversal. */
    private void asset(HttpExchange ex, String path) throws IOException {
        String name = path.substring("/assets/".length());
        if (!name.matches("(img/)?[a-z0-9]+\\.(css|svg)")) { send(ex, 404, "text/plain", "Not found"); return; }
        try (var in = DemoShop.class.getResourceAsStream("/static/" + name)) {
            if (in == null) { send(ex, 404, "text/plain", "Not found"); return; }
            send(ex, 200, name.endsWith("css") ? "text/css" : "image/svg+xml", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static String image(Product p) { return "/assets/img/" + (p.id <= 4 ? "p" + p.id : "default") + ".svg"; }

    /** Sample rating and list price for display only; the charged price is Product.price. */
    private static String offer(Product p) {
        String[] rating = {"4.4", "4.6", "4.2", "4.1"};
        if (p.id > 4) return "";
        int off = 15 + p.id * 5;
        return "<p class='rating'><b>" + rating[p.id - 1] + " &#9733;</b> sample rating</p><p class='deal'><s>Rs. "
                + (p.price * 100 / (100 - off)) + "</s> <span class='badge'>" + off + "% off</span></p>";
    }

    private String card(Product p) {
        return "<li class='product card'><img src='" + image(p) + "' alt=''><a href='/product?id=" + p.id + "'>" + esc(p.name)
                + "</a><p class='cost'>Rs. " + p.price + "</p>" + offer(p)
                + "<form method='post' action='/cart'><input type='hidden' name='action' value='add'><input type='hidden' name='id' value='" + p.id
                + "'><button class='add'" + (p.stock > 0 ? ">Add to Cart" : " disabled>Out of stock") + "</button></form></li>";
    }

    private String grid(List<Product> list) {
        StringBuilder h = new StringBuilder("<ul id='results' class='grid'>");
        list.forEach(p -> h.append(card(p)));
        return h.append("</ul>").toString();
    }

    private void home(HttpExchange ex, Session s) throws IOException {
        StringBuilder cats = new StringBuilder("<h2>Shop by category</h2><div class='cats'>");
        String[][] c = {{"Mouse", "Mice", "1"}, {"Keyboard", "Keyboards", "2"}, {"Hub", "Hubs", "3"}, {"Webcam", "Webcams", "4"}};
        for (String[] x : c) cats.append("<a class='card' href='/products?q=").append(x[0]).append("'><img src='/assets/img/p")
                .append(x[2]).append(".svg' alt=''>").append(x[1]).append("</a>");
        layout(ex, s, "Home", "<section class='hero'><div><p>Demo store offers</p><h1>Upgrade your desk setup</h1><p>Accessories for work and play.</p>"
                + "<a class='btn' href='/products'>Shop all products</a></div><img src='/assets/img/p2.svg' alt=''></section>"
                + "<div class='promos'><div>Work-from-home picks</div><div>Sample discounts up to 35%</div><div>Demo checkout, no payment</div></div>"
                + cats + "</div><h2>Featured products</h2>" + grid(search("")));
    }

    private void productList(HttpExchange ex, Session s, String q) throws IOException {
        List<Product> found = search(q);
        page(ex, s, "Products", grid(found) + (found.isEmpty() ? "<p id='no-results'>No products found</p>" : ""));
    }

    private void productPage(HttpExchange ex, Session s, Map<String, String> f) throws IOException {
        Product p = products.get(Integer.parseInt(f.getOrDefault("id", "0")));
        if (p == null) { send(ex, 404, "text/plain", "Product not found"); return; }
        page(ex, s, "Product", "<div class='detail card'><img src='" + image(p) + "' alt=''><div><h2 id='name'>" + esc(p.name) + "</h2>"
                + offer(p) + "<p class='cost'>Rs. <span id='price'>" + p.price + "</span></p><p id='description'>" + esc(p.description)
                + "</p><p id='availability' class='" + (p.stock > 0 ? "yes" : "no") + "'>" + (p.stock > 0 ? "In stock" : "Out of stock") + "</p>"
                + "<form method='post' action='/cart'><input type='hidden' name='action' value='add'><input type='hidden' name='id' value='" + p.id
                + "'><button id='add-to-cart'" + (p.stock > 0 ? "" : " disabled") + ">Add to Cart</button></form></div></div>");
    }

    private void cart(HttpExchange ex, Session s, Map<String, String> f, boolean post) throws IOException {
        String err = "";
        if (post) {
            Product p = products.get(Integer.parseInt(f.getOrDefault("id", "0")));
            String action = f.getOrDefault("action", "");
            if (p == null) err = "Product not found";
            else if (action.equals("remove")) s.cart.remove(p.id);
            else {
                String raw = action.equals("add") ? String.valueOf(s.cart.getOrDefault(p.id, 0) + 1) : f.getOrDefault("quantity", "");
                if (!raw.matches("\\d{1,6}") || Integer.parseInt(raw) < 1) err = "Quantity must be a whole number of at least 1";
                else if (Integer.parseInt(raw) > p.stock) err = "Only " + p.stock + " in stock";
                else s.cart.put(p.id, Integer.parseInt(raw));
            }
        }
        s.cart.keySet().retainAll(products.keySet());
        page(ex, s, "Cart", msg(err) + (s.cart.isEmpty() ? "<p id='empty-cart'>Your cart is empty</p>"
                : table(s, true) + "<a class='btn' id='checkout' href='/checkout'>Checkout</a>"));
    }

    private String table(Session s, boolean editable) {
        StringBuilder h = new StringBuilder("<div class='card scroll'><table>");
        int total = 0;
        for (Map.Entry<Integer, Integer> e : s.cart.entrySet()) {
            Product p = products.get(e.getKey());
            total += p.price * e.getValue();
            h.append("<tr class='item'><td><img src='").append(image(p)).append("' alt=''>").append(esc(p.name)).append("</td><td>");
            if (editable) {
                h.append("<form method='post' action='/cart'><input type='hidden' name='action' value='update'><input type='hidden' name='id' value='")
                 .append(p.id).append("'><input id='qty-").append(p.id).append("' name='quantity' value='").append(e.getValue())
                 .append("'><button id='update-").append(p.id).append("'>Update</button></form><form method='post' action='/cart'>")
                 .append("<input type='hidden' name='action' value='remove'><input type='hidden' name='id' value='").append(p.id)
                 .append("'><button id='remove-").append(p.id).append("'>Remove</button></form>");
            } else h.append(e.getValue());
            h.append("</td><td>Rs. ").append(p.price * e.getValue()).append("</td></tr>");
        }
        return h.append("</table></div><p class='total'>Total: Rs. <span id='total'>").append(total).append("</span></p>").toString();
    }

    private void checkout(HttpExchange ex, Session s, Map<String, String> f, boolean post) throws IOException {
        if (s.email == null) { redirect(ex, "/login"); return; }
        s.cart.keySet().retainAll(products.keySet());
        if (s.cart.isEmpty()) { redirect(ex, "/cart"); return; }
        String name = f.getOrDefault("fullName", "").trim(), addr = f.getOrDefault("address", "").trim(),
                city = f.getOrDefault("city", "").trim(), pin = f.getOrDefault("pincode", "").trim();
        String err = "";
        if (post) {
            if (name.isEmpty() || addr.isEmpty() || city.isEmpty() || pin.isEmpty()) err = "All fields are required";
            else if (!pin.matches("[1-9]\\d{5}")) err = "Enter a valid 6-digit PIN code";
            else { s.orderId = "ORD-" + nextOrder++; s.cart.clear(); redirect(ex, "/confirmation"); return; }
        }
        page(ex, s, "Checkout", "<div class='split'><div><h2>Order summary</h2>" + table(s, false) + "</div><div class='card panel'><h2>Delivery address</h2>" + msg(err) + "<form method='post' action='/checkout'>"
                + input("fullName", "Full name", "text", name) + input("address", "Address", "text", addr)
                + input("city", "City", "text", city) + input("pincode", "PIN code", "text", pin)
                + "<button id='place-order'>Place order (demo, no payment)</button></form></div></div>");
    }

    // ---------- helpers ----------
    private List<Product> search(String q) {
        String needle = q.trim().toLowerCase();
        List<Product> out = new ArrayList<>();
        products.values().forEach(p -> { if (p.name.toLowerCase().contains(needle)) out.add(p); });
        return out;
    }

    private Session session(HttpExchange ex) {
        String cookie = ex.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            Matcher m = Pattern.compile("SID=([\\w-]+)").matcher(cookie);
            if (m.find() && sessions.containsKey(m.group(1))) return sessions.get(m.group(1));
        }
        String id = UUID.randomUUID().toString();
        Session s = new Session();
        sessions.put(id, s);
        ex.getResponseHeaders().add("Set-Cookie", "SID=" + id + "; Path=/; HttpOnly; SameSite=Lax");
        return s;
    }

    private static Map<String, String> params(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null || raw.isEmpty()) return m;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            m.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return m;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;").replace("\"", "&quot;");
    }
    private static String msg(String err) { return err.isEmpty() ? "" : "<p id='error'>" + esc(err) + "</p>"; }
    private static String input(String id, String label, String type, String value) {
        return "<p><label for='" + id + "'>" + label + "</label> <input id='" + id + "' name='" + id + "' type='" + type + "' value='" + esc(value) + "'></p>";
    }

    private void page(HttpExchange ex, Session s, String title, String body) throws IOException {
        layout(ex, s, title, "<h1>" + title + "</h1>" + body);
    }

    private void layout(HttpExchange ex, Session s, String title, String body) throws IOException {
        int items = s.cart.values().stream().mapToInt(Integer::intValue).sum();
        String q = params(ex.getRequestURI().getRawQuery()).getOrDefault("q", "");
        String account = s.email == null ? "<a href='/login'>Login</a><a href='/register'>Register</a>"
                : "<span id='user'>" + esc(s.email) + "</span><form method='post' action='/logout'><button id='logout'>Logout</button></form>";
        send(ex, 200, "text/html", "<!doctype html><html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>" + title + " | VoltCart</title><link rel='stylesheet' href='/assets/style.css'></head><body>"
                + "<header><a class='logo' href='/'>&#9889; VoltCart</a><form class='search' action='/products'><input id='search' name='q' placeholder='Search electronics' aria-label='Search' value='"
                + esc(q) + "'><button id='search-button'>Search</button></form><nav><a href='/products'>Products</a>" + account
                + "<a href='/cart'>&#128722; Cart <b class='count'>" + items + "</b></a></nav></header><main>" + body
                + "</main><footer>VoltCart is a demo store for test automation. No real sales.</footer></body></html>");
    }

    private void redirect(HttpExchange ex, String to) throws IOException {
        ex.getResponseHeaders().set("Location", to);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    private void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }
}
