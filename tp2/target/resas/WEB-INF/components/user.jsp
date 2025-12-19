<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>User</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<h2>Utilisateur ${user.login}</h2>
<div>
    Login : ${user.login}<br>
    <form method="post" action="userlist" target="_parent">
        <label for="name">Prénom : <input type="text" name="name" id="name" value="${user.name}"></label>&nbsp;
        <input type="submit" value="Modification">
        <input type="hidden" name="login" value="${user.login}">
        <input type="hidden" name="action" value="update">
    </form>
    <br>
</div>
</body>
</html>