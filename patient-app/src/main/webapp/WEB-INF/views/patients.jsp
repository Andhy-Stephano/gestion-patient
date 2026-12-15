<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="mg.gestion.patient.model.Patient" %>
<%@ page import="mg.gestion.patient.model.Utilisateur" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    Utilisateur utilisateur = (Utilisateur) request.getAttribute("utilisateur");
    boolean medecin = utilisateur != null && "MEDECIN".equalsIgnoreCase(utilisateur.getRole());
    DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Patients - Gestion de Patient</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: "Segoe UI", Arial, sans-serif; background: #eef2f7; color: #1f2937; }
        header { display: flex; align-items: center; justify-content: space-between;
                 padding: 16px 32px; background: #1e293b; color: #fff; }
        header h1 { margin: 0; font-size: 18px; }
        header .compte { display: flex; align-items: center; gap: 16px; font-size: 13px; }
        header .role { background: #334155; padding: 3px 9px; border-radius: 999px; }
        header a { color: #93c5fd; text-decoration: none; }
        header a:hover { text-decoration: underline; }
        main { padding: 28px 32px; }
        .barre { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
        .barre h2 { margin: 0; font-size: 20px; }
        .bouton { display: inline-block; padding: 9px 16px; border-radius: 8px; border: 0;
                  font-size: 14px; font-weight: 600; cursor: pointer; text-decoration: none; }
        .bouton-principal { background: #2563eb; color: #fff; }
        .bouton-principal:hover { background: #1d4ed8; }
        .bouton-danger { background: #fee2e2; color: #b91c1c; }
        .bouton-danger:hover { background: #fecaca; }
        .bouton-modifier { background: #e0e7ff; color: #3730a3; }
        .bouton-modifier:hover { background: #c7d2fe; }
        table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 12px;
                overflow: hidden; box-shadow: 0 6px 20px rgba(15, 23, 42, .08); }
        th, td { padding: 12px 14px; text-align: left; font-size: 14px; }
        thead th { background: #f1f5f9; color: #475569; font-size: 12px; text-transform: uppercase;
                   letter-spacing: .04em; }
        tbody tr { border-top: 1px solid #eef2f7; }
        tbody tr:hover { background: #f8fafc; }
        td.actions { white-space: nowrap; }
        td.actions form { display: inline; }
        .vide { padding: 28px; text-align: center; color: #94a3b8; background: #fff; border-radius: 12px; }
        .puce-sexe { font-weight: 600; }
        .bouton-qr { background: #dcfce7; color: #166534; }
        .bouton-qr:hover { background: #bbf7d0; }
        .note { margin-top: 14px; color: #64748b; font-size: 13px; }
    </style>
</head>
<body>
<header>
    <h1>Gestion de Patient</h1>
    <div class="compte">
        <% if (utilisateur != null) { %>
        <span><%= Html.escape(utilisateur.getLogin()) %></span>
        <span class="role"><%= Html.escape(utilisateur.getRole()) %></span>
        <% } %>
        <a href="<%= ctx %>/logout">Deconnexion</a>
    </div>
</header>
<main>
    <div class="barre">
        <h2><%= medecin ? "Liste des patients" : "Mon dossier" %></h2>
        <% if (medecin) { %>
        <a class="bouton bouton-principal" href="<%= ctx %>/patients/new">Nouveau patient</a>
        <% } %>
    </div>

    <% if (patients == null || patients.isEmpty()) { %>
    <div class="vide">Aucun patient a afficher.</div>
    <% } else { %>
    <table>
        <thead>
        <tr>
            <th>N&deg;</th>
            <th>Nom et prenom</th>
            <th>Sexe</th>
            <th>Date de naissance</th>
            <th>Telephone</th>
            <th>Adresse</th>
            <th>QR</th>
            <% if (medecin) { %><th>Actions</th><% } %>
        </tr>
        </thead>
        <tbody>
        <% for (Patient patient : patients) { %>
        <tr>
            <td><%= patient.getId() %></td>
            <td><%= Html.escape(patient.getNomComplet()) %></td>
            <td class="puce-sexe"><%= Html.escape(patient.getSexe()) %></td>
            <td><%= patient.getDateNaissance() == null ? "" : formatDate.format(patient.getDateNaissance()) %></td>
            <td><%= Html.escape(patient.getTelephone()) %></td>
            <td><%= Html.escape(patient.getAdresse()) %></td>
            <td class="actions">
                <a class="bouton bouton-qr" href="<%= ctx %>/patients/qr?id=<%= patient.getId() %>">QR / Fiche</a>
                <a class="bouton bouton-modifier" href="<%= ctx %>/consultations?id=<%= patient.getId() %>">Consultations</a>
            </td>
            <% if (medecin) { %>
            <td class="actions">
                <a class="bouton bouton-modifier" href="<%= ctx %>/patients/edit?id=<%= patient.getId() %>">Modifier</a>
                <form method="post" action="<%= ctx %>/patients/delete"
                      onsubmit="return confirm('Supprimer ce patient ?');">
                    <input type="hidden" name="id" value="<%= patient.getId() %>">
                    <button type="submit" class="bouton bouton-danger">Supprimer</button>
                </form>
            </td>
            <% } %>
        </tr>
        <% } %>
        </tbody>
    </table>
    <p class="note">Ajout patient = formulaire ici (meme projet). Le QR se genere automatiquement via RabbitMQ (consumer <code>consume.bat</code>) ou en lot via <code>run.bat</code>.</p>
    <% } %>
</main>
</body>
</html>
