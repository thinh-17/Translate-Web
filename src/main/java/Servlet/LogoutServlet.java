package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet này xử lý việc đăng xuất của người dùng.
 */
@WebServlet("/logout") // Ánh xạ servlet này tới URL /logout
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Lấy session hiện tại (nếu có)
        HttpSession session = req.getSession(false); // 'false' nghĩa là không tạo session mới nếu chưa có

        if (session != null) {
            // 2. Hủy session (xóa tất cả attribute, bao gồm "user")
            session.invalidate();
            System.out.println("DEBUG: Session đã được hủy (Đăng xuất thành công).");
        } else {
            System.out.println("DEBUG: Yêu cầu /logout nhưng không tìm thấy session nào.");
        }

        // 3. Chuyển hướng người dùng về trang chủ
        resp.sendRedirect("index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}
