package com.upec.proyecto.model;

public class ProductoCard {
    public int id;
    public String nombre;
    public String descripcionCorta;
    public double precio;
    public String imagenUrl;   // lo que viene de la BD (p.ej. "assets/img/products/x.jpg")
    public String displayUrl;  // URL lista para poner en <img src="...">

    public ProductoCard(int id, String nombre, String descripcionCorta, double precio, String imagenUrl, String contextPath) {
        this.id = id;
        this.nombre = nombre;
        this.descripcionCorta = descripcionCorta;
        this.precio = precio;
        this.imagenUrl = imagenUrl;

        // Si la BD trae una ruta relativa, la prefixeamos con el contextPath
        if (imagenUrl == null || imagenUrl.isBlank()) {
            this.displayUrl = contextPath + "/assets/img/product_default.png";
        } else if (imagenUrl.startsWith("http://") || imagenUrl.startsWith("https://") || imagenUrl.startsWith("/")) {
            this.displayUrl = imagenUrl;
        } else {
            this.displayUrl = contextPath + "/" + imagenUrl;
        }
    }
}
