<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="fr.univlyon1.m1if.m1if03.daos.Dao" %>
<%@ page import="fr.univlyon1.m1if.m1if03.classes.User" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Reservations</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <meta http-equiv="refresh" content="5">
</head>
<body>
<h2>Liste des réservations</h2>
<table>
    <thead>
    <td>Complète</td>
    <td>Titre</td>
    <td>Date</td>
    <td>Début</td>
    <td>Fin</td>
    <td>Joueurs</td>
    <td></td>
    <td>Commentaires</td>
    </thead>
    <c:forEach var="resa" items="${applicationScope.resas}">
    <form method="POST" action="resalist">
        <tr id="${resa.hashCode()}">
            <td>${resa.completed ? "&#x2611;" : "&#x2610;"}</td>
            <td><em>${resa.title}</em></td>
            <td><em>${resa.startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))}</em></td>
            <td><em>${resa.startDate.format(DateTimeFormatter.ofPattern("HH:mm"))}</em></td>
            <td><em>${resa.endDate.format(DateTimeFormatter.ofPattern("HH:mm"))}</em></td>
            <td><em>

                <c:forEach var="playerId" items="${resa.playersId}">
                    <c:set var="user" value="${applicationScope.users.findOne(playerId)}" />
                    ${user.name}<br>
                </c:forEach>
            </em></td>
            <td>
                <c:forEach var="c" items="${resa.comments}">
                    ${c}<br>
                </c:forEach>
                <textarea name='commentData'></textarea>
            </td>
            <td><input type='submit' name='comment' value='Commenter'></td>
        </tr>
        <input type='hidden' name='operation' value='update'>
        <input type='hidden' name='index' value='${applicationScope.resas.indexOf(resa)}'>
    </form>
    </c:forEach>
</table>
</body>
</html>