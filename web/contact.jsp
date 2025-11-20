<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="es">
<head>
    <title>Zay Shop - Contacto</title>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link rel="apple-touch-icon" href="${cpath}/assets/img/apple-icon.png">
    <link rel="shortcut icon" type="image/x-icon" href="${cpath}/assets/img/favicon.ico">

    <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="${cpath}/assets/css/templatemo.css">
    <link rel="stylesheet" href="${cpath}/assets/css/custom.css">
    <link rel="stylesheet" href="${cpath}/assets/css/fontawesome.min.css">

    <!-- Fuentes -->
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@100;200;300;400;500;700;900&display=swap">

    <!-- Leaflet -->
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
          integrity="sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=" crossorigin=""/>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"
            integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=" crossorigin=""></script>
</head>

<body>
<!-- Top Nav -->
<nav class="navbar navbar-expand-lg bg-dark navbar-light d-none d-lg-block" id="templatemo_nav_top">
    <div class="container text-light">
        <div class="w-100 d-flex justify-content-between">
            <div>
                <i class="fa fa-envelope mx-2"></i>
                <a class="navbar-sm-brand text-light text-decoration-none" href="mailto:contacto@zayshop.ec">contacto@zayshop.ec</a>
                <i class="fa fa-phone mx-2"></i>
                <a class="navbar-sm-brand text-light text-decoration-none" href="tel:+59362850000">+593 6 285 0000</a>
            </div>
            <div>
                <a class="text-light" href="https://facebook.com" target="_blank"><i class="fab fa-facebook-f fa-sm fa-fw me-2"></i></a>
                <a class="text-light" href="https://www.instagram.com/" target="_blank"><i class="fab fa-instagram fa-sm fa-fw me-2"></i></a>
                <a class="text-light" href="https://twitter.com/" target="_blank"><i class="fab fa-twitter fa-sm fa-fw me-2"></i></a>
                <a class="text-light" href="https://www.linkedin.com/" target="_blank"><i class="fab fa-linkedin fa-sm fa-fw"></i></a>
            </div>
        </div>
    </div>
</nav>

<!-- Header -->
<nav class="navbar navbar-expand-lg navbar-light shadow">
    <div class="container d-flex justify-content-between align-items-center">
        <a class="navbar-brand text-success logo h1 align-self-center" href="${cpath}/index.jsp">Zay</a>
        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse"
                data-bs-target="#templatemo_main_nav" aria-controls="navbarSupportedContent"
                aria-expanded="false" aria-label="Toggle navigation"><span class="navbar-toggler-icon"></span></button>

        <div class="align-self-center collapse navbar-collapse flex-fill d-lg-flex justify-content-lg-between" id="templatemo_main_nav">
            <div class="flex-fill">
                <ul class="nav navbar-nav d-flex justify-content-between mx-lg-auto">
                    <li class="nav-item"><a class="nav-link" href="${cpath}/index.jsp">Home</a></li>
                    <li class="nav-item"><a class="nav-link" href="${cpath}/about.jsp">About</a></li>
                    <li class="nav-item"><a class="nav-link" href="${cpath}/shop.jsp">Shop</a></li>
                    <li class="nav-item"><a class="nav-link" href="${cpath}/contact.jsp">Contact</a></li>
                </ul>
            </div>
        </div>
    </div>
</nav>

<!-- Título -->
<div class="container-fluid bg-light py-5">
    <div class="col-md-8 m-auto text-center">
        <h1 class="h1">Contáctanos</h1>
        <p>Estamos en <strong>Tulcán, Ecuador</strong>. Escríbenos o visítanos; estaremos felices de ayudarte.</p>
    </div>
</div>

<!-- Info + Mapa -->
<div class="container py-5">
    <div class="row g-4">
        <div class="col-lg-5">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <h5 class="card-title mb-3">Zay Shop Tulcán</h5>
                    <p class="mb-2"><i class="fas fa-map-marker-alt me-2 text-success"></i>
                        <strong>Dirección:</strong> Av. Universitaria y Sucre, Edif. Plaza Norte, Local 205, Tulcán 040150, Ecuador
                    </p>
                    <p class="mb-2"><i class="fa fa-phone me-2 text-success"></i>
                        <strong>Teléfono:</strong> <a href="tel:+59362850000" class="text-decoration-none">+593 6 285 0000</a>
                    </p>
                    <p class="mb-2"><i class="fab fa-whatsapp me-2 text-success"></i>
                        <strong>WhatsApp:</strong> <a href="https://wa.me/593987654321" target="_blank" class="text-decoration-none">+593 98 765 4321</a>
                    </p>
                    <p class="mb-2"><i class="fa fa-envelope me-2 text-success"></i>
                        <strong>Email:</strong> <a href="mailto:contacto@zayshop.ec" class="text-decoration-none">contacto@zayshop.ec</a>
                    </p>
                    <p class="mb-0"><i class="fa fa-clock me-2 text-success"></i>
                        <strong>Horario:</strong> Lun–Vie 09:00–18:00, Sáb 09:00–14:00
                    </p>
                </div>
            </div>
        </div>
        <div class="col-lg-7">
            <div id="mapid" style="width: 100%; height: 380px; border-radius: 0.75rem;" class="shadow-sm"></div>
        </div>
    </div>
</div>

<script>
    // Coordenadas aproximadas de Tulcán, Ecuador
    const lat = 0.811, lng = -77.717;  // puedes afinar si lo deseas

    const map = L.map('mapid', {
        scrollWheelZoom: false,
        zoomControl: true
    }).setView([lat, lng], 14);

    // Tiles de OpenStreetMap (no requiere token)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);

    const popupHtml = `
        <b>Zay Shop Tulcán</b><br/>
        Av. Universitaria y Sucre, Edif. Plaza Norte, Local 205<br/>
        Tulcán, Ecuador<br/>
        <a href="https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=17/${lat}/${lng}" target="_blank">Ver en mapa</a>
    `;

    L.marker([lat, lng]).addTo(map).bindPopup(popupHtml).openPopup();
</script>

<!-- Formulario de contacto (frontend) -->
<div class="container pb-5">
    <div class="row pt-4">
        <form class="col-md-9 m-auto" method="post" role="form" action="#">
            <div class="row">
                <div class="form-group col-md-6 mb-3">
                    <label for="name">Nombre</label>
                    <input type="text" class="form-control mt-1" id="name" name="name" placeholder="Tu nombre">
                </div>
                <div class="form-group col-md-6 mb-3">
                    <label for="email">Email</label>
                    <input type="email" class="form-control mt-1" id="email" name="email" placeholder="tu@email.com">
                </div>
            </div>
            <div class="mb-3">
                <label for="subject">Asunto</label>
                <input type="text" class="form-control mt-1" id="subject" name="subject" placeholder="¿Cómo podemos ayudarte?">
            </div>
            <div class="mb-3">
                <label for="message">Mensaje</label>
                <textarea class="form-control mt-1" id="message" name="message" placeholder="Escribe tu mensaje..." rows="6"></textarea>
            </div>
            <div class="row">
                <div class="col text-end mt-2">
                    <button type="submit" class="btn btn-success btn-lg px-3">Enviar</button>
                </div>
            </div>
        </form>
    </div>
</div>

<!-- Footer -->
<footer class="bg-dark" id="tempaltemo_footer">
    <div class="container">
        <div class="row">
            <div class="col-md-4 pt-5">
                <h2 class="h2 text-success border-bottom pb-3 border-light logo">Zay Shop</h2>
                <ul class="list-unstyled text-light footer-link-list">
                    <li><i class="fas fa-map-marker-alt fa-fw"></i> Av. Universitaria y Sucre, Tulcán</li>
                    <li><i class="fa fa-phone fa-fw"></i> <a class="text-decoration-none" href="tel:+59362850000">+593 6 285 0000</a></li>
                    <li><i class="fa fa-envelope fa-fw"></i> <a class="text-decoration-none" href="mailto:contacto@zayshop.ec">contacto@zayshop.ec</a></li>
                </ul>
            </div>

            <div class="col-md-4 pt-5">
                <h2 class="h2 text-light border-bottom pb-3 border-light">Productos</h2>
                <ul class="list-unstyled text-light footer-link-list">
                    <li><a class="text-decoration-none" href="#">Luxury</a></li>
                    <li><a class="text-decoration-none" href="#">Sport Wear</a></li>
                    <li><a class="text-decoration-none" href="#">Men's Shoes</a></li>
                    <li><a class="text-decoration-none" href="#">Women's Shoes</a></li>
                    <li><a class="text-decoration-none" href="#">Popular Dress</a></li>
                    <li><a class="text-decoration-none" href="#">Gym Accessories</a></li>
                    <li><a class="text-decoration-none" href="#">Sport Shoes</a></li>
                </ul>
            </div>

            <div class="col-md-4 pt-5">
                <h2 class="h2 text-light border-bottom pb-3 border-light">Más información</h2>
                <ul class="list-unstyled text-light footer-link-list">
                    <li><a class="text-decoration-none" href="${cpath}/index.jsp">Home</a></li>
                    <li><a class="text-decoration-none" href="${cpath}/about.jsp">About Us</a></li>
                    <li><a class="text-decoration-none" href="#">Shop Locations</a></li>
                    <li><a class="text-decoration-none" href="#">FAQs</a></li>
                    <li><a class="text-decoration-none" href="${cpath}/contact.jsp">Contact</a></li>
                </ul>
            </div>
        </div>

        <div class="row text-light mb-4">
            <div class="col-12 mb-3"><div class="w-100 my-3 border-top border-light"></div></div>
            <div class="col-auto me-auto">
                <ul class="list-inline text-left footer-icons">
                    <li class="list-inline-item border border-light rounded-circle text-center">
                        <a class="text-light text-decoration-none" target="_blank" href="http://facebook.com/"><i class="fab fa-facebook-f fa-lg fa-fw"></i></a>
                    </li>
                    <li class="list-inline-item border border-light rounded-circle text-center">
                        <a class="text-light text-decoration-none" target="_blank" href="https://www.instagram.com/"><i class="fab fa-instagram fa-lg fa-fw"></i></a>
                    </li>
                    <li class="list-inline-item border border-light rounded-circle text-center">
                        <a class="text-light text-decoration-none" target="_blank" href="https://twitter.com/"><i class="fab fa-twitter fa-lg fa-fw"></i></a>
                    </li>
                    <li class="list-inline-item border border-light rounded-circle text-center">
                        <a class="text-light text-decoration-none" target="_blank" href="https://www.linkedin.com/"><i class="fab fa-linkedin fa-lg fa-fw"></i></a>
                    </li>
                </ul>
            </div>
            <div class="col-auto">
                <label class="sr-only" for="subscribeEmail">Email address</label>
                <div class="input-group mb-2">
                    <input type="text" class="form-control bg-dark border-light" id="subscribeEmail" placeholder="Email address">
                    <div class="input-group-text btn-success text-light">Subscribe</div>
                </div>
            </div>
        </div>
    </div>

    <div class="w-100 bg-black py-3">
        <div class="container">
            <div class="row pt-2">
                <div class="col-12">
                    <p class="text-left text-light">
                        Copyright &copy; 2025 Zay Shop
                        | Designed by <a rel="sponsored" href="https://templatemo.com" target="_blank">TemplateMo</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</footer>

<!-- Scripts -->
<script src="${cpath}/assets/js/jquery-1.11.0.min.js"></script>
<script src="${cpath}/assets/js/jquery-migrate-1.2.1.min.js"></script>
<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
<script src="${cpath}/assets/js/templatemo.js"></script>
<script src="${cpath}/assets/js/custom.js"></script>
</body>
</html>
