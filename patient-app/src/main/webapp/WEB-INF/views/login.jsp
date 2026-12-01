<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    String erreur = (String) request.getAttribute("erreur");
    String loginSaisi = (String) request.getAttribute("loginSaisi");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - Gestion de Patient</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center;
               font-family: "Segoe UI", Arial, sans-serif; background: #eef2f7; color: #1f2937; }
        .carte { width: 360px; background: #fff; border-radius: 14px; padding: 32px;
                 box-shadow: 0 10px 30px rgba(15, 23, 42, .12); }
        h1 { margin: 0 0 4px; font-size: 22px; }
        p.sous-titre { margin: 0 0 24px; color: #6b7280; font-size: 14px; }
        label { display: block; font-size: 13px; font-weight: 600; margin: 14px 0 6px; }
        input { width: 100%; padding: 10px 12px; border: 1px solid #d1d5db; border-radius: 8px; font-size: 14px; }
        input:focus { outline: none; border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37, 99, 235, .15); }
        button { width: 100%; margin-top: 22px; padding: 11px; border: 0; border-radius: 8px;
                 background: #2563eb; color: #fff; font-size: 15px; font-weight: 600; cursor: pointer; }
        button:hover { background: #1d4ed8; }
        .erreur { margin-top: 16px; padding: 10px 12px; border-radius: 8px;
                  background: #fef2f2; color: #b91c1c; font-size: 13px; }
        .aide { margin-top: 20px; font-size: 12px; color: #9ca3af; text-align: center; line-height: 1.6; }
    </style>
</head>
<body>
<div class="carte">
    <h1>Gestion de Patient</h1>
    <p class="sous-titre">Connectez-vous pour continuer</p>
    <form method="post" action="<%= ctx %>/login">
        <label for="login">Identifiant</label>
        <input id="login" name="login" type="text" required autofocus
               value="<%= Html.escape(loginSaisi) %>">
        <label for="password">Mot de passe</label>
        <input id="password" name="password" type="password" required>
        <button type="submit">Se connecter</button>
    </form>
    <% if (erreur != null) { %>
    <div class="erreur"><%= Html.escape(erreur) %></div>
    <% } %>
    <div class="aide">
        Demo : medecin / medecin123<br>
        Demo : patient / patient123
    </div>
</div>
</body>
</html>
