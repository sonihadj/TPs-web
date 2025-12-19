<%@ page import="fr.univlyon1.m1if.m1if03.classes.User" %>
<%@ page import="fr.univlyon1.m1if.m1if03.daos.Dao" %>
<%@ page import="javax.naming.InvalidNameException" %>
<%@ page import="javax.naming.NameNotFoundException" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Users</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <meta http-equiv="refresh" content="5">
</head>
<body>

<h2>Liste des utilisateurs connectés</h2>
<p>Il y a actuellement ${applicationScope.users.findAll().size()} utilisateur(s) connect&eacute;(s) :</p>
<ul>
    <c:forEach items="${applicationScope.users.findAll()}" var="u">
        <li>${u.login} : <strong><a href="${pageContext.request.contextPath}/user?user=${u.login}">${u.name}</a></strong></li>
    </c:forEach>
</ul>
<p><a href="${pageContext.request.contextPath}/interface">Retour aux réservations</a> </p>
</body>
</html>
