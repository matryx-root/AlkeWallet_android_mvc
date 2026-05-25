<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AlkeWallet | Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css">
</head>
<body class="login-page">
<main class="auth-shell">
    <section class="auth-panel">
        <div class="brand-mark">A</div>
        <h1>AlkeWallet</h1>
        <p>Gestiona tu saldo, depositos y retiros desde una billetera web MVC.</p>

        <c:if test="${not empty flashMessage}">
            <div class="alert ${flashType}">${flashMessage}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" class="form-stack">
            <label>
                Correo electronico
                <input type="email" name="correo" placeholder="valentina@alke.cl" required>
            </label>
            <label>
                Password
                <input type="password" name="password" placeholder="123456" required>
            </label>
            <button type="submit">Ingresar</button>
        </form>

        <div class="demo-users">
            <strong>Usuarios demo</strong>
            <span>valentina@alke.cl / 123456</span>
            <span>javier@alke.cl / 123456</span>
            <span>antonio@alke.cl / 123456</span>
        </div>
    </section>
</main>
</body>
</html>
