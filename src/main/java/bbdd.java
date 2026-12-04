import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "Controlador", urlPatterns = {"/bd", "/controlador"})
public class bbdd extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/gestion_estudiantes?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "daw2";
    private static final String PASS = "";

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String operacion = request.getParameter("operacion");
        if (operacion == null) {
            operacion = "consulta";
        }

        List<Alu> listaAlumnos = new ArrayList<>();
        String errorMsg = null;
        int filasAfectadas = -1;
        String titulo = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {

                if ("alta".equals(operacion)) {
                    titulo = "Usa JDBC para grabar un registro en una tabla";
                    int id = Integer.parseInt(request.getParameter("id"));
                    String curso = request.getParameter("curso");
                    String nombre = request.getParameter("nombre");

                    String insertSql = "INSERT INTO alumnos (id, curso, nombre) VALUES (?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                        pstmt.setInt(1, id);
                        pstmt.setString(2, curso);
                        pstmt.setString(3, nombre);
                        filasAfectadas = pstmt.executeUpdate();
                    }

                } else {
                    titulo = "Usa JDBC para recuperar registros de una tabla";
                    String sql = request.getParameter("consultasql");
                    if (sql == null || sql.trim().isEmpty()) {
                        sql = "SELECT * FROM alumnos";
                    }

                    try (Statement stmt = conn.createStatement()) {
                        boolean esSelect = stmt.execute(sql);
                        if (esSelect) {
                            try (ResultSet rs = stmt.getResultSet()) {
                                while (rs.next()) {
                                    listaAlumnos.add(new Alu(
                                            rs.getInt("id"),
                                            rs.getString("curso"),
                                            rs.getString("nombre")
                                    ));
                                }
                            }
                        } else {
                            filasAfectadas = stmt.getUpdateCount();
                        }
                    }
                }
            }
        } catch (ClassNotFoundException | SQLException | NumberFormatException e) {
            errorMsg = e.getMessage();
            e.printStackTrace();
        }

        try (PrintWriter out = response.getWriter()) {
            out.println("<!doctype html>");
            out.println("<html lang='es'><head><meta charset='UTF-8'><title>Gestión Estudiantes</title>");
            out.println("<style>");
            out.println("body { background-color: chartreuse; color: dimgrey; font-family: Arial, sans-serif; }");
            out.println("h1, h2 { color: black; text-align: center; }");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<h2>" + titulo + "</h2><hr>");

            if (errorMsg != null) {
                out.println("<p style='color:red;'><b>Error:</b> " + errorMsg + "</p>");
            } else if ("alta".equals(operacion) || filasAfectadas >= 0) {
                out.println("<p>Filas afectadas: " + filasAfectadas + "</p>");
            } else {
                out.println("id curso nombre<br>");
                for (Alu a : listaAlumnos) {
                    out.println(a.getId() + " " + a.getCurso() + " " + a.getNombre() + "<br>");
                }
            }

            out.println("<br><a href='" + request.getContextPath() + "/'>Volver</a>");
            out.println("</body></html>");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}