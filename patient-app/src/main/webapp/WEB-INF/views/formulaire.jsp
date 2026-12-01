<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="mg.gestion.patient.model.Patient" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    String mode = (String) request.getAttribute("mode");
    String erreur = (String) request.getAttribute("erreur");
    boolean creation = !"modification".equals(mode);
    String dateValeur = patient.getDateNaissance() == null ? "" : patient.getDateNaissance().toString();
    String sexe = patient.getSexe() == null ? "" : patient.getSexe();
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= creation ? "Nouveau patient" : "Modifier un patient" %> - Gestion de Patient</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: "Segoe UI", Arial, sans-serif; background: #eef2f7; color: #1f2937; }
        header { display: flex; align-items: center; justify-content: space-between;
                 padding: 16px 32px; background: #1e293b; color: #fff; }
        header h1 { margin: 0; font-size: 18px; }
        header a { color: #93c5fd; text-decoration: none; font-size: 13px; }
        header a:hover { text-decoration: underline; }
        main { padding: 28px 32px; display: flex; justify-content: center; }
        .carte { width: 100%; max-width: 560px; background: #fff; border-radius: 12px; padding: 28px;
                 box-shadow: 0 6px 20px rgba(15, 23, 42, .08); }
        .carte h2 { margin: 0 0 20px; font-size: 20px; }
        .grille { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
        .champ-large { grid-column: 1 / -1; }
        label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; }
        input, select { width: 100%; padding: 10px 12px; border: 1px solid #d1d5db; border-radius: 8px;
                        font-size: 14px; background: #fff; }
        input:focus, select:focus { outline: none; border-color: #2563eb;
                        box-shadow: 0 0 0 3px rgba(37, 99, 235, .15); }
        .actions { display: flex; gap: 12px; margin-top: 26px; }
        .bouton { padding: 10px 18px; border-radius: 8px; border: 0; font-size: 14px;
                  font-weight: 600; cursor: pointer; text-decoration: none; }
        .bouton-principal { background: #2563eb; color: #fff; }
        .bouton-principal:hover { background: #1d4ed8; }
        .bouton-secondaire { background: #e2e8f0; color: #334155; }
        .bouton-secondaire:hover { background: #cbd5e1; }
        .erreur { margin-bottom: 18px; padding: 10px 12px; border-radius: 8px;
                  background: #fef2f2; color: #b91c1c; font-size: 13px; }
    </style>
</head>
<body>
<header>
    <h1>Gestion de Patient</h1>
    <a href="<%= ctx %>/patients">Retour a la liste</a>
</header>
<main>
    <div class="carte">
        <h2><%= creation ? "Nouveau patient" : "Modifier le patient" %></h2>
        <% if (erreur != null) { %>
        <div class="erreur"><%= Html.escape(erreur) %></div>
        <% } %>
        <form method="post" action="<%= ctx %>/patients/save">
            <input type="hidden" name="id" value="<%= patient.getId() %>">
            <div class="grille">
                <div>
                    <label for="nom">Nom</label>
                    <input id="nom" name="nom" type="text" required value="<%= Html.escape(patient.getNom()) %>">
                </div>
                <div>
                    <label for="prenom">Prenom</label>
                    <input id="prenom" name="prenom" type="text" required value="<%= Html.escape(patient.getPrenom()) %>">
                </div>
                <div>
                    <label for="sexe">Sexe</label>
                    <select id="sexe" name="sexe" required>
                        <option value="">-- Choisir --</option>
                        <option value="M" <%= "M".equals(sexe) ? "selected" : "" %>>Masculin</option>
                        <option value="F" <%= "F".equals(sexe) ? "selected" : "" %>>Feminin</option>
                    </select>
                </div>
                <div>
                    <label for="dateNaissance">Date de naissance</label>
                    <input id="dateNaissance" name="dateNaissance" type="date" required value="<%= dateValeur %>">
                </div>
                <div>
                    <label for="telephone">Telephone</label>
                    <input id="telephone" name="telephone" type="text" value="<%= Html.escape(patient.getTelephone()) %>">
                </div>
                <div class="champ-large">
                    <label for="adresse">Adresse</label>
                    <input id="adresse" name="adresse" type="text" value="<%= Html.escape(patient.getAdresse()) %>">
                </div>
            </div>
            <div class="actions">
                <button type="submit" class="bouton bouton-principal">Enregistrer</button>
                <a class="bouton bouton-secondaire" href="<%= ctx %>/patients">Annuler</a>
            </div>
        </form>
    </div>
</main>
</body>
</html>
