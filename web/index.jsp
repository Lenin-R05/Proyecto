<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zay eCommerce - Home</title>
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="assets/css/styles-mejorados.css">
    
    <style>
        /* Estilos para el botón MICONTA en el navbar */
        .miconta-dropdown {
            position: relative;
        }
        
        .miconta-btn {
            background: linear-gradient(135deg, #5cb85c 0%, #4cae4c 100%);
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 25px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(92, 184, 92, 0.4);
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }
        
        .miconta-btn:hover {
            background: linear-gradient(135deg, #4cae4c 0%, #449d44 100%);
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(92, 184, 92, 0.6);
        }
        
        .miconta-dropdown-menu {
            display: none;
            position: absolute;
            top: 100%;
            right: 0;
            background: white;
            min-width: 320px;
            border-radius: 15px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.15);
            z-index: 1000;
            margin-top: 10px;
            overflow: hidden;
            animation: slideDown 0.3s ease;
        }
        
        .miconta-dropdown-menu.show {
            display: block;
        }
        
        @keyframes slideDown {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .miconta-menu-header {
            background: linear-gradient(135deg, #5cb85c 0%, #4cae4c 100%);
            color: white;
            padding: 15px 20px;
            font-weight: bold;
            font-size: 1.1rem;
        }
        
        .miconta-menu-section {
            padding: 10px 0;
            border-bottom: 1px solid #f0f0f0;
        }
        
        .miconta-menu-section:last-child {
            border-bottom: none;
        }
        
        .miconta-menu-item {
            display: flex;
            align-items: center;
            padding: 12px 20px;
            color: #333;
            text-decoration: none;
            transition: all 0.2s ease;
            gap: 12px;
        }
        
        .miconta-menu-item:hover {
            background: #f0f9f0;
            padding-left: 25px;
            color: #5cb85c;
        }
        
        .miconta-menu-item i {
            width: 20px;
            text-align: center;
            font-size: 1.1rem;
        }
        
        .miconta-section-title {
            padding: 10px 20px 5px;
            font-size: 0.75rem;
            font-weight: bold;
            text-transform: uppercase;
            color: #999;
            letter-spacing: 1px;
        }

        /* Estilos para las tarjetas de productos */
        .product-card {
            border: none;
            border-radius: 15px;
            overflow: hidden;
            transition: all 0.3s ease;
            box-shadow: 0 2px 10px rgba(0,0,0,0.08);
            height: 100%;
            background: white;
        }

        .product-card:hover {
            transform: translateY(-10px);
            box-shadow: 0 8px 25px rgba(0,0,0,0.15);
        }

        .product-img-container {
            position: relative;
            overflow: hidden;
            height: 280px;
            background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .product-img-container img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            transition: transform 0.4s ease;
        }

        .product-card:hover .product-img-container img {
            transform: scale(1.1);
        }

        .product-badge {
            position: absolute;
            top: 15px;
            right: 15px;
            background: #5cb85c;
            color: white;
            padding: 5px 15px;
            border-radius: 20px;
            font-size: 0.85rem;
            font-weight: 600;
            z-index: 2;
        }

        .product-badge.sale {
            background: #dc3545;
        }

        .product-badge.new {
            background: #17a2b8;
        }

        .product-badge.popular {
            background: #ffc107;
            color: #333;
        }

        .product-body {
            padding: 20px;
        }

        .product-category {
            color: #6c757d;
            font-size: 0.85rem;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            margin-bottom: 8px;
            font-weight: 600;
        }

        .product-title {
            font-size: 1.25rem;
            font-weight: 600;
            color: #333;
            margin-bottom: 10px;
            min-height: 60px;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }

        .product-description {
            color: #666;
            font-size: 0.9rem;
            margin-bottom: 15px;
            min-height: 45px;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }

        .product-price {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 15px;
        }

        .price-current {
            font-size: 1.75rem;
            font-weight: bold;
            color: #5cb85c;
        }

        .price-original {
            font-size: 1.1rem;
            color: #999;
            text-decoration: line-through;
        }

        .product-rating {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 15px;
        }

        .stars {
            color: #ffc107;
        }

        .rating-count {
            color: #6c757d;
            font-size: 0.9rem;
        }

        .product-actions {
            display: flex;
            gap: 10px;
        }

        .btn-add-cart {
            flex: 1;
            background: #5cb85c;
            color: white;
            border: none;
            padding: 12px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s ease;
            cursor: pointer;
        }

        .btn-add-cart:hover {
            background: #4cae4c;
            transform: translateY(-2px);
        }

        .btn-view-details {
            background: white;
            color: #5cb85c;
            border: 2px solid #5cb85c;
            padding: 12px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s ease;
            text-decoration: none;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .btn-view-details:hover {
            background: #5cb85c;
            color: white;
        }

        .section-title {
            font-size: 2.5rem;
            font-weight: bold;
            margin-bottom: 15px;
            color: #333;
        }

        .section-subtitle {
            color: #666;
            font-size: 1.1rem;
            margin-bottom: 50px;
        }

        .stock-indicator {
            display: inline-block;
            padding: 3px 10px;
            border-radius: 12px;
            font-size: 0.8rem;
            font-weight: 600;
            margin-bottom: 10px;
        }

        .stock-high {
            background: #d4edda;
            color: #155724;
        }

        .stock-low {
            background: #fff3cd;
            color: #856404;
        }

        .stock-out {
            background: #f8d7da;
            color: #721c24;
        }

        @keyframes pulse {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.05); }
        }
    </style>
</head>
<body>
    <div style="background: #2c3e50; color: white; padding: 10px 0;">
        <div class="container">
            <div class="row">
                <div class="col-md-6">
                    <i class="fas fa-envelope me-2"></i>info@company.com
                    <i class="fas fa-phone ms-3 me-2"></i>010-020-0340
                </div>
                <div class="col-md-6 text-end">
                    <a href="#" class="text-white me-3"><i class="fab fa-facebook"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-instagram"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-twitter"></i></a>
                    <a href="#" class="text-white"><i class="fab fa-linkedin"></i></a>
                </div>
            </div>
        </div>
    </div>
    
    <nav class="navbar navbar-expand-lg navbar-light bg-white shadow-sm">
        <div class="container">
            <a class="navbar-brand" href="index.jsp" style="color: #5cb85c; font-size: 1.8rem; font-weight: bold;">
                Zay
            </a>
            
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav mx-auto">
                    <li class="nav-item">
                        <a class="nav-link active" href="${pageContext.request.contextPath}/index.jsp">Home</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/about.jsp">About</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/shop.jsp">Shop</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/contact.jsp">Contact</a>
                    </li>
                </ul>
                
                <ul class="navbar-nav">
                    <li class="nav-item miconta-dropdown">
                        <button class="miconta-btn" id="miconta-dropdown-btn">
                            <i class="fas fa-calculator"></i>
                            <span>MI CONTA</span>
                            <i class="fas fa-chevron-down"></i>
                        </button>
                        
                        <div class="miconta-dropdown-menu" id="miconta-dropdown-menu">
                            <div class="miconta-menu-header">
                                <i class="fas fa-chart-line me-2"></i>
                                Sistema de Contabilidad
                            </div>
                            
                            <div class="miconta-menu-section">
                                <a href="${pageContext.request.contextPath}/miconta.jsp" class="miconta-menu-item">
                                    <i class="fas fa-home"></i>
                                    <span>Dashboard</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/panel-contable.jsp" class="miconta-menu-item">
                                    <i class="fas fa-chart-pie"></i>
                                    <span>Panel Contable</span>
                                </a>
                            </div>
                            
                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Estados Financieros</div>
                                
                                <a href="${pageContext.request.contextPath}/estados-financieros.jsp" class="miconta-menu-item">
                                    <i class="fas fa-chart-line"></i>
                                    <span>Estados Financieros</span>
                                </a>
                                
                                <a href="${pageContext.request.contextPath}/balance-general" class="miconta-menu-item">
                                    <i class="fas fa-balance-scale"></i>
                                    <span>Balance General</span>
                                </a>
                                
                                <a href="${pageContext.request.contextPath}/auditoria.jsp" class="miconta-menu-item">
                                    <i class="fas fa-search-dollar"></i>
                                    <span>Auditoría</span>
                                </a>
                            </div>
                            
                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Facturación</div>
                                <a href="${pageContext.request.contextPath}/factura.jsp" class="miconta-menu-item">
                                    <i class="fas fa-file-invoice-dollar"></i>
                                    <span>Facturación</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/libro-diario.jsp" class="miconta-menu-item">
                                    <i class="fas fa-book"></i>
                                    <span>Libro Diario</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/libro-mayor.jsp" class="miconta-menu-item">
                                    <i class="fas fa-book-open"></i>
                                    <span>Libro Mayor</span>
                                </a>
                            </div>
                            
                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Movimientos</div>
                                
                                <a href="${pageContext.request.contextPath}/ingresos.jsp" class="miconta-menu-item">
                                    <i class="fas fa-arrow-circle-up text-success"></i>
                                    <span>Ingresos</span>
                                </a>
                                
                                <a href="${pageContext.request.contextPath}/EgresosServlet?accion=listar" class="miconta-menu-item">
                                    <i class="fas fa-arrow-circle-down text-danger"></i>
                                    <span>Egresos</span>
                                </a>
                            </div>
                            
                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Gestión de Cuentas</div>
                                <a href="${pageContext.request.contextPath}/cuentas-cobrar.jsp" class="miconta-menu-item">
                                    <i class="fas fa-hand-holding-usd text-info"></i>
                                    <span>Cuentas por Cobrar</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/cuentas-pagar.jsp" class="miconta-menu-item">
                                    <i class="fas fa-money-check-alt text-warning"></i>
                                    <span>Cuentas por Pagar</span>
                                </a>
                            </div>
                            
                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Otros</div>
                                <a href="${pageContext.request.contextPath}/inventario-contable.jsp" class="miconta-menu-item">
                                    <i class="fas fa-boxes text-primary"></i>
                                    <span>Inventario</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/reportes.jsp" class="miconta-menu-item">
                                    <i class="fas fa-chart-bar text-success"></i>
                                    <span>Reportes & Gráficos</span>
                                </a>
                            </div>

                            <div class="miconta-menu-section">
                                <div class="miconta-section-title">Herramientas</div>
                                <a href="${pageContext.request.contextPath}/calculadora-contable.jsp" class="miconta-menu-item">
                                    <i class="fas fa-calculator text-dark"></i>
                                    <span>Calculadora Contable</span>
                                </a>
                            </div>
                        </div>
                    </li>
                    
                    <li class="nav-item ms-3">
                        <c:choose>
                            <c:when test="${not empty sessionScope.usuarioCorreo}">
                                <span class="badge bg-success me-2">
                                    <i class="fas fa-user me-1"></i>${sessionScope.usuarioNombre}
                                </span>
                                <a href="${pageContext.request.contextPath}/CarritoServlet" class="btn btn-outline-success btn-sm">
                                    <i class="fas fa-shopping-cart"></i>
                                    <span class="badge bg-danger">0</span>
                                </a>
                                <a href="${pageContext.request.contextPath}/LoginServlet?accion=logout" class="btn btn-outline-danger btn-sm ms-2">
                                    Cerrar Sesión
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-success btn-sm">Iniciar Sesión</a>
                            </c:otherwise>
                        </c:choose>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <div id="template-mo-zay-hero-carousel" class="carousel slide" data-bs-ride="carousel">
        <ol class="carousel-indicators">
            <li data-bs-target="#template-mo-zay-hero-carousel" data-bs-slide-to="0" class="active"></li>
            <li data-bs-target="#template-mo-zay-hero-carousel" data-bs-slide-to="1"></li>
            <li data-bs-target="#template-mo-zay-hero-carousel" data-bs-slide-to="2"></li>
        </ol>
        <div class="carousel-inner">
            <div class="carousel-item active">
                <div class="container">
                    <div class="row p-5">
                        <div class="mx-auto col-md-8 col-lg-6 order-lg-last">
                            <img class="img-fluid" src="./assets/img/banner_img_01.jpg" alt="">
                        </div>
                        <div class="col-lg-6 mb-0 d-flex align-items-center">
                            <div class="text-align-left align-self-center">
                                <h1 class="h1 text-success"><b>Zay</b> eCommerce</h1>
                                <h3 class="h2">Plataforma moderna de gestión</h3>
                                <p>
                                    Bienvenido a Zay Shop. Inicia sesión para explorar todas las funcionalidades.
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="carousel-item">
                <div class="container">
                    <div class="row p-5">
                        <div class="mx-auto col-md-8 col-lg-6 order-lg-last">
                            <img class="img-fluid" src="./assets/img/banner_img_02.jpg" alt="">
                        </div>
                        <div class="col-lg-6 mb-0 d-flex align-items-center">
                            <div class="text-align-left">
                                <h1 class="h1">Contabilidad Integrada</h1>
                                <h3 class="h2">Gestiona tu negocio eficientemente</h3>
                                <p>
                                    Sistema completo de contabilidad y gestión empresarial.
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="carousel-item">
                <div class="container">
                    <div class="row p-5">
                        <div class="mx-auto col-md-8 col-lg-6 order-lg-last">
                            <img class="img-fluid" src="./assets/img/banner_img_03.jpg" alt="">
                        </div>
                        <div class="col-lg-6 mb-0 d-flex align-items-center">
                            <div class="text-align-left">
                                <h1 class="h1">Reportes en Tiempo Real</h1>
                                <h3 class="h2">Toma decisiones informadas</h3>
                                <p>
                                    Accede a estados financieros y reportes detallados al instante.
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <a class="carousel-control-prev text-decoration-none w-auto ps-3" href="#template-mo-zay-hero-carousel" role="button" data-bs-slide="prev">
            <i class="fas fa-chevron-left"></i>
        </a>
        <a class="carousel-control-next text-decoration-none w-auto pe-3" href="#template-mo-zay-hero-carousel" role="button" data-bs-slide="next">
            <i class="fas fa-chevron-right"></i>
        </a>
    </div>

    <!-- Sección de Productos Destacados -->
    <section class="container py-5">
        <div class="row text-center pt-3">
            <div class="col-lg-6 m-auto">
                <h1 class="section-title">Productos Destacados</h1>
                <p class="section-subtitle">
                    Descubre nuestra amplia selección de productos de todas las categorías con los mejores precios
                </p>
            </div>
        </div>
        
        <div class="row g-4">
            <!-- Producto 1: Laptop Gaming -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge new">Nuevo</span>
                        <img src="https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=500" alt="Laptop Gaming">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Tecnología</div>
                        <h3 class="product-title">Laptop Gaming Pro RTX 4060</h3>
                        <p class="product-description">
                            Potente laptop con procesador Intel i7, 16GB RAM, RTX 4060 y pantalla 165Hz para gaming extremo.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="rating-count">(4.8) 245 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$1,299.99</span>
                            <span class="price-original">$1,799.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=1" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 2: Auriculares Inalámbricos -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge sale">-40%</span>
                        <img src="https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500" alt="Auriculares Inalámbricos">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Audio</div>
                        <h3 class="product-title">Auriculares Bluetooth Premium ANC</h3>
                        <p class="product-description">
                            Cancelación activa de ruido, 30 horas de batería, audio Hi-Fi y diseño ergonómico ultra cómodo.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                            </div>
                            <span class="rating-count">(5.0) 892 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$149.99</span>
                            <span class="price-original">$249.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=2" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 3: Smartwatch Deportivo -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge popular">Popular</span>
                        <img src="https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=500" alt="Smartwatch">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-low">Pocas Unidades</span>
                        <div class="product-category">Wearables</div>
                        <h3 class="product-title">Smartwatch Fitness Pro 5</h3>
                        <p class="product-description">
                            Monitor de salud 24/7, GPS integrado, resistente al agua, más de 100 modos deportivos.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="far fa-star"></i>
                            </div>
                            <span class="rating-count">(4.3) 567 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$199.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=3" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 4: Cámara Fotográfica -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge new">Nuevo</span>
                        <img src="https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=500" alt="Cámara">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Fotografía</div>
                        <h3 class="product-title">Cámara Mirrorless 4K 60fps</h3>
                        <p class="product-description">Sensor Full Frame 45MP, grabación 4K 60fps, autoenfoque avanzado y estabilización de 5 ejes.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="rating-count">(4.7) 324 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$1,899.99</span>
                            <span class="price-original">$2,399.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=4" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 5: Mochila Inteligente -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge sale">-25%</span>
                        <img src="https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500" alt="Mochila">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Accesorios</div>
                        <h3 class="product-title">Mochila Antirobo USB Inteligente</h3>
                        <p class="product-description">
                            Puerto USB integrado, compartimento laptop 17", resistente al agua, diseño ergonómico.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                            </div>
                            <span class="rating-count">(4.9) 1,234 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$59.99</span>
                            <span class="price-original">$79.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=5" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 6: Tablet Pro -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge">Premium</span>
                        <img src="https://images.unsplash.com/photo-1561154464-82e9adf32764?w=500" alt="Tablet">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Tablets</div>
                        <h3 class="product-title">Tablet Pro 12.9" 5G + Stylus</h3>
                        <p class="product-description">
                            Pantalla OLED 120Hz, procesador M2, 256GB almacenamiento, incluye stylus y teclado magnético.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="rating-count">(4.6) 478 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$999.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=6" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 7: Teclado Mecánico RGB -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge popular">Popular</span>
                        <img src="https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500" alt="Teclado">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Periféricos</div>
                        <h3 class="product-title">Teclado Mecánico Gaming RGB</h3>
                        <p class="product-description">
                            Switches mecánicos blue, iluminación RGB personalizable, reposamuñecas incluido, anti-ghosting.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                            </div>
                            <span class="rating-count">(5.0) 2,145 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$89.99</span>
                            <span class="price-original">$129.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=7" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 8: Monitor Curvo 4K -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge sale">-30%</span>
                        <img src="https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=500" alt="Monitor">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-low">Últimas Unidades</span>
                        <div class="product-category">Monitores</div>
                        <h3 class="product-title">Monitor Curvo 32" 4K 144Hz</h3>
                        <p class="product-description">
                            Panel VA curvo, resolución 4K UHD, 144Hz refresh rate, HDR400, ideal para gaming y diseño.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="rating-count">(4.8) 689 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$449.99</span>
                            <span class="price-original">$649.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=8" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 9: Drone con Cámara 4K -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge new">Nuevo</span>
                        <img src="https://images.unsplash.com/photo-1473968512647-3e447244af8f?w=500" alt="Drone">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Drones</div>
                        <h3 class="product-title">Drone Profesional 4K GPS</h3>
                        <p class="product-description">
                            Cámara 4K estabilizada, GPS, regreso automático, 30 min de vuelo, control remoto incluido.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="far fa-star"></i>
                            </div>
                            <span class="rating-count">(4.4) 412 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$599.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=9" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 10: Silla Gamer Ergonómica -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge sale">-35%</span>
                        <img src="https://images.unsplash.com/photo-1598550476439-6847785fcea6?w=500" alt="Silla Gamer">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Muebles</div>
                        <h3 class="product-title">Silla Gamer Pro Ergonómica RGB</h3>
                        <p class="product-description">
                            Cuero PU premium, soporte lumbar ajustable, reposabrazos 4D, reclinable 180°, iluminación RGB.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star-half-alt"></i>
                            </div>
                            <span class="rating-count">(4.7) 1,567 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$259.99</span>
                            <span class="price-original">$399.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=10" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 11: Mouse Gaming Inalámbrico -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge popular">Popular</span>
                        <img src="https://images.unsplash.com/photo-1527814050087-3793815479db?w=500" alt="Mouse Gaming">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Periféricos</div>
                        <h3 class="product-title">Mouse Gaming Inalámbrico 25K DPI</h3>
                        <p class="product-description">
                            Sensor óptico 25000 DPI, 11 botones programables, batería 70 horas, RGB personalizable.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                            </div>
                            <span class="rating-count">(4.9) 3,421 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$79.99</span>
                            <span class="price-original">$119.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=11" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Producto 12: Impresora Multifuncional -->
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card product-card">
                    <div class="product-img-container">
                        <span class="product-badge">Oferta</span>
                        <img src="https://images.unsplash.com/photo-1612815154858-60aa4c59eaa6?w=500" alt="Impresora">
                    </div>
                    <div class="product-body">
                        <span class="stock-indicator stock-high">En Stock</span>
                        <div class="product-category">Oficina</div>
                        <h3 class="product-title">Impresora Multifuncional WiFi Color</h3>
                        <p class="product-description">
                            Imprime, escanea y copia. WiFi integrado, impresión doble cara automática, 20 ppm color.
                        </p>
                        <div class="product-rating">
                            <div class="stars">
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="fas fa-star"></i>
                                <i class="far fa-star"></i>
                            </div>
                            <span class="rating-count">(4.2) 876 reseñas</span>
                        </div>
                        <div class="product-price">
                            <span class="price-current">$179.99</span>
                            <span class="price-original">$249.99</span>
                        </div>
                        <div class="product-actions">
                            <button class="btn-add-cart">
                                <i class="fas fa-shopping-cart me-2"></i>Agregar
                            </button>
                            <a href="shop-single.jsp?id=12" class="btn-view-details">
                                <i class="fas fa-eye"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Botón para ver más productos -->
        <div class="row mt-5">
            <div class="col-12 text-center">
                <a href="${pageContext.request.contextPath}/shop.jsp" class="btn btn-success btn-lg px-5 py-3" style="border-radius: 50px; box-shadow: 0 4px 15px rgba(92, 184, 92, 0.3);">
                    <i class="fas fa-shopping-bag me-2"></i>Ver Todos los Productos
                    <i class="fas fa-arrow-right ms-2"></i>
                </a>
            </div>
        </div>
    </section>

    <!-- Sección de Características -->
    <section style="background: linear-gradient(135deg, #5cb85c 0%, #4cae4c 100%); padding: 60px 0; color: white;">
        <div class="container">
            <div class="row text-center">
                <div class="col-md-3 mb-4">
                    <i class="fas fa-shipping-fast" style="font-size: 3rem; margin-bottom: 15px;"></i>
                    <h4>Envío Gratis</h4>
                    <p>En compras mayores a $50</p>
                </div>
                <div class="col-md-3 mb-4">
                    <i class="fas fa-undo-alt" style="font-size: 3rem; margin-bottom: 15px;"></i>
                    <h4>Devolución Gratis</h4>
                    <p>30 días de garantía</p>
                </div>
                <div class="col-md-3 mb-4">
                    <i class="fas fa-lock" style="font-size: 3rem; margin-bottom: 15px;"></i>
                    <h4>Pago Seguro</h4>
                    <p>Transacciones protegidas</p>
                </div>
                <div class="col-md-3 mb-4">
                    <i class="fas fa-headset" style="font-size: 3rem; margin-bottom: 15px;"></i>
                    <h4>Soporte 24/7</h4>
                    <p>Atención al cliente siempre</p>
                </div>
            </div>
        </div>
    </section>

    <footer class="bg-dark" id="tempaltemo_footer">
        <div class="container">
            <div class="row">
                <div class="col-md-4 pt-5">
                    <h2 class="h2 text-success border-bottom pb-3 border-light logo">Zay Shop</h2>
                    <ul class="list-unstyled text-light footer-link-list">
                        <li>
                            <i class="fas fa-map-marker-alt fa-fw"></i>
                            Tulcán, Carchi, Ecuador
                        </li>
                        <li>
                            <i class="fa fa-phone fa-fw"></i>
                            <a class="text-decoration-none" href="tel:010-020-0340">010-020-0340</a>
                        </li>
                        <li>
                            <i class="fa fa-envelope fa-fw"></i>
                            <a class="text-decoration-none" href="mailto:info@company.com">info@company.com</a>
                        </li>
                    </ul>
                </div>
            </div>
            <div class="row text-light mb-4">
                <div class="col-12 mb-3">
                    <div class="w-100 my-3 border-top border-light"></div>
                </div>
                <div class="col-auto me-auto">
                    <p class="text-left text-light">
                        &copy; 2025 Proyecto Universidad - Desarrollado por <a rel="sponsored" class="text-light" href="#" target="_blank">James Erazo</a>
                    </p>
                </div>
            </div>
        </div>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const btnMenu = document.getElementById('miconta-dropdown-btn');
            const menu = document.getElementById('miconta-dropdown-menu');

            if (btnMenu && menu) {
                // 1. Mostrar/Ocultar el menú al hacer clic en el botón
                btnMenu.addEventListener('click', function(event) {
                    event.stopPropagation();
                    menu.classList.toggle('show');
                });

                // 2. Cerrar el menú si se hace clic fuera de él
                window.addEventListener('click', function(e) {
                    if (menu.classList.contains('show') && !menu.contains(e.target) && !btnMenu.contains(e.target)) {
                        menu.classList.remove('show');
                    }
                });
            }

            // Funcionalidad de agregar al carrito con animación
            const addToCartButtons = document.querySelectorAll('.btn-add-cart');
            addToCartButtons.forEach(button => {
                button.addEventListener('click', function() {
                    // Animación de éxito
                    const originalText = this.innerHTML;
                    const originalBg = this.style.background;
                    
                    this.innerHTML = '<i class="fas fa-check me-2"></i>¡Agregado!';
                    this.style.background = '#28a745';
                    this.disabled = true;
                    
                    // Efecto de vibración
                    this.style.animation = 'pulse 0.5s';
                    
                    setTimeout(() => {
                        this.innerHTML = originalText;
                        this.style.background = originalBg;
                        this.disabled = false;
                        this.style.animation = '';
                    }, 2000);
                    
                    // Aquí puedes agregar la lógica AJAX para agregar al carrito
                    console.log('Producto agregado al carrito');
                });
            });
        });

        // Animación de entrada para las tarjetas
        const observerOptions = {
            threshold: 0.1,
            rootMargin: '0px 0px -50px 0px'
        };

        const observer = new IntersectionObserver(function(entries) {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.style.opacity = '0';
                    entry.target.style.transform = 'translateY(20px)';
                    
                    setTimeout(() => {
                        entry.target.style.transition = 'all 0.6s ease';
                        entry.target.style.opacity = '1';
                        entry.target.style.transform = 'translateY(0)';
                    }, 100);
                    
                    observer.unobserve(entry.target);
                }
            });
        }, observerOptions);

        document.querySelectorAll('.product-card').forEach(card => {
            observer.observe(card);
        });
    </script>
</body>
</html>