<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AlkeWallet | Wallet</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-brand">
        <div class="brand-mark small">A</div>
        <span>AlkeWallet MVC</span>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <button class="ghost-button" type="submit">Cerrar sesion</button>
    </form>
</header>

<main class="wallet-shell">
    <section class="balance-hero">
        <div>
            <span class="eyebrow">Saldo disponible</span>
            <h1>Hola, ${dashboard.usuario.nombre}</h1>
            <p>Cuenta activa en pesos chilenos</p>
        </div>
        <strong>${dashboard.saldoDisponible}</strong>
    </section>

    <c:if test="${not empty flashMessage}">
        <div class="alert ${flashType}">${flashMessage}</div>
    </c:if>

    <section class="actions-grid">
        <article class="action-card">
            <h2>Depositar fondos</h2>
            <p>Aumenta el saldo disponible de la wallet.</p>
            <form method="post" action="${pageContext.request.contextPath}/wallet/deposit" class="inline-form">
                <input type="number" name="monto" min="1" step="1" placeholder="Monto CLP" required>
                <button type="submit">Depositar</button>
            </form>
        </article>

        <article class="action-card">
            <h2>Retirar fondos</h2>
            <p>Descuenta fondos desde el saldo disponible.</p>
            <form method="post" action="${pageContext.request.contextPath}/wallet/withdraw" class="inline-form">
                <input type="number" name="monto" min="1" step="1" placeholder="Monto CLP" required>
                <button class="secondary" type="submit">Retirar</button>
            </form>
        </article>
    </section>

    <section class="history-panel">
        <div class="section-title">
            <h2>Historial de movimientos</h2>
            <span>${dashboard.movimientos.size()} registros</span>
        </div>

        <c:choose>
            <c:when test="${empty dashboard.movimientos}">
                <p class="empty-state">Aun no existen movimientos para esta cuenta.</p>
            </c:when>
            <c:otherwise>
                <div class="movement-list">
                    <c:forEach var="movimiento" items="${dashboard.movimientos}">
                        <div class="movement-item">
                            <div>
                                <strong>${movimiento.titulo}</strong>
                                <span>${movimiento.detalle} · ${movimiento.fecha}</span>
                            </div>
                            <em class="${movimiento.cssClass}">${movimiento.monto}</em>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
