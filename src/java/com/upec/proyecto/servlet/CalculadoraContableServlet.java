package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Este servlet actúa como controlador para la página de la calculadora contable.
 * Su único trabajo es interceptar la solicitud y mostrar el JSP correspondiente.
 */
@WebServlet(name = "CalculadoraContableServlet", urlPatterns = {"/calculadora-contable"})
public class CalculadoraContableServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Simplemente reenvía la solicitud al archivo JSP de la vista
        request.getRequestDispatcher("/calculadora-contable.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // En caso de que se use POST, hacer lo mismo que doGet
        doGet(request, response);
    }
}