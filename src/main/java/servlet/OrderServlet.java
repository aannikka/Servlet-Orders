package servlet;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import entities.Order;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import repositories.OrderDAO;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@WebServlet(urlPatterns = "/api/orders/*")
public class OrderServlet extends HttpServlet {

    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    private OrderDAO orderDAO = new OrderDAO();
    private ObjectMapper mapper;

    @Override
    public void init() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("GET{}", req.getRequestURI());
        resp.setContentType(CONTENT_TYPE);

        String path = req.getPathInfo();
        if (path == null || path.equals("/"))  {
            List<Order> orders = orderDAO.findAll();
            writeJson(resp, HttpServletResponse.SC_OK, orders);
            return;
        }

        Long id = parseId(path, resp);
        if (id == null) {
            return;
        }

        Optional<Order> order = orderDAO.findById(id);
        if (order.isPresent()) {
            writeJson(resp, HttpServletResponse.SC_OK, order.get());
        } else {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Order not found");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("POST{}", req.getRequestURI());
        resp.setContentType(CONTENT_TYPE);
        try {
            Order order = mapper.readValue(req.getInputStream(), Order.class);
            Order savedOrder = orderDAO.save(order);
            writeJson(resp, HttpServletResponse.SC_CREATED, savedOrder);
        } catch (Exception e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid order data");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("PUT{}", req.getRequestURI());
        resp.setContentType(CONTENT_TYPE);

        Long id = parseId(req.getPathInfo(), resp);
        if (id == null) {
            return;
        }

        if(orderDAO.findById(id).isEmpty()) {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Order not found");
            return;
        }

        Order order = mapper.readValue(req.getInputStream(), Order.class);
        order.setId(id);
        Order updatedOrder = orderDAO.update(order).orElseThrow();
        writeJson(resp, HttpServletResponse.SC_OK, updatedOrder);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("DELETE{}", req.getRequestURI());
        resp.setContentType(CONTENT_TYPE);

        Long id = parseId(req.getPathInfo(), resp);
        if(id == null) {
            return;
        }

        if(orderDAO.delete(id)) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Order not found");
        }
    }


    private Long parseId(String path, HttpServletResponse resp) throws IOException {
        if (path == null || path.equals("/"))  {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Order id is required");
            return null;
        }

        try {
            return Long.parseLong(path.substring(1));
        } catch (NumberFormatException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid order id format");
            return null;
        }
    }

    private void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        mapper.writeValue(resp.getWriter(), body);
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        mapper.writeValue(resp.getWriter(), new ErrorResponse(message));
    }

    private record ErrorResponse(String error) {
    }
}
