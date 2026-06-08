package servlet;

import entities.Order;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repositories.OrderDAO;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServletTest {

    @Mock
    private OrderDAO orderDAO;

    @Mock
    private HttpServletRequest request;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private HttpServletResponse response;

    @InjectMocks
    private OrderServlet servlet;

    @BeforeEach
    public void init() {
        servlet.init();
    }

    @Nested
    class DoGet {

        @Test
        @DisplayName("ID is null (get all orders)")
        public void doGet_resultAllOrders_whenIdIsNull() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders");
            when(request.getPathInfo()).thenReturn(null);
            when(orderDAO.findAll()).thenReturn(List.of(new Order()));

            servlet.doGet(request, response);

            verify(response).setStatus(HttpServletResponse.SC_OK);
            verify(orderDAO).findAll();
        }

        @Test
        @DisplayName("Order is exist")
        public void doGet_resultOrder_whenOrderIsExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/1");
            when(request.getPathInfo()).thenReturn("/1");
            when(orderDAO.findById(1L)).thenReturn(Optional.of(new Order()));

            servlet.doGet(request, response);

            verify(response).setStatus(HttpServletResponse.SC_OK);
        }

        @Test
        @DisplayName("Order isn't exist")
        public void doGet_result404_whenOrderIsNotExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/99");
            when(request.getPathInfo()).thenReturn("/99");
            when(orderDAO.findById(99L)).thenReturn(Optional.empty());

            servlet.doGet(request, response);

            verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Nested
    class DoPost {

        @Test
        @DisplayName("Order is correct")
        public void doPost_resultCreated_whenOrderIsCorrect() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders");

            String json = "{\"cost\": 500.0}";
            when(request.getInputStream()).thenReturn(mockInputStream(json));
            when(orderDAO.save(any(Order.class))).thenReturn(new Order());

            servlet.doPost(request, response);

            verify(response).setStatus(HttpServletResponse.SC_CREATED);
            verify(orderDAO).save(any(Order.class));
        }

        @Test
        @DisplayName("Order body is invalid")
        public void doPost_resultBadRequest_whenJsonIsInvalid() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders");

            String invalidJson = "{\"cost\": \"---\"}";
            when(request.getInputStream()).thenReturn(mockInputStream(invalidJson));

            servlet.doPost(request, response);

            verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Nested
    class DoPut {

        @Test
        @DisplayName("Order is exist")
        public void doPut_resultUpdated_whenOrderIsExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/1");
            when(request.getPathInfo()).thenReturn("/1");
            when(orderDAO.findById(1L)).thenReturn(Optional.of(new Order()));

            String json = "{\"cost\": 999.0}";
            when(request.getInputStream()).thenReturn(mockInputStream(json));
            when(orderDAO.update(any(Order.class))).thenReturn(Optional.of(new Order()));

            servlet.doPut(request, response);

            verify(response).setStatus(HttpServletResponse.SC_OK);
            verify(orderDAO).update(any(Order.class));
        }

        @Test
        @DisplayName("Order isn't exist")
        public void doPut_result404_whenOrderIsNotExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/99");
            when(request.getPathInfo()).thenReturn("/99");

            when(orderDAO.findById(99L)).thenReturn(Optional.empty());

            servlet.doPut(request, response);

            verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
            verify(orderDAO, never()).update(any(Order.class));
        }
    }

    @Nested
    class DoDelete {

        @Test
        @DisplayName("Order is exist")
        public void doDelete_resultNoContent_whenOrderIsExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/1");
            when(request.getPathInfo()).thenReturn("/1");
            when(orderDAO.delete(1L)).thenReturn(true);

            servlet.doDelete(request, response);

            verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
        }

        @Test
        @DisplayName("Order isn't exist")
        public void doDelete_result404_whenOrderIsNotExist() throws IOException {
            when(request.getRequestURI()).thenReturn("/api/orders/99");
            when(request.getPathInfo()).thenReturn("/99");
            when(orderDAO.delete(99L)).thenReturn(false);

            servlet.doDelete(request, response);

            verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private ServletInputStream mockInputStream(String jsonContent) {
        InputStream stream = new ByteArrayInputStream(jsonContent.getBytes());
        return new ServletInputStream() {
            @Override public int read() throws IOException { return stream.read(); }
            @Override public boolean isFinished() { return false; }
            @Override public boolean isReady() { return true; }
            @Override public void setReadListener(ReadListener readListener) {}
        };
    }
}