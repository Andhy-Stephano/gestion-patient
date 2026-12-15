<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="mg.gestion.patient.model.Patient" %>
<%@ page import="mg.gestion.patient.model.Consultation" %>
<%@ page import="mg.gestion.patient.model.Utilisateur" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    List<Consultation> consultations = (List<Consultation>) request.getAttribute("consultations");
    Integer annee = (Integer) request.getAttribute("annee");
    Utilisateur utilisateur = (Utilisateur) request.getAttribute("utilisateur");
    boolean medecin = utilisateur != null && "MEDECIN".equalsIgnoreCase(utilisateur.getRole());
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Consultations - Gestion de Patient</title>
    <style>
        *{box-sizing:border-box} body{margin:0;font-family:"Segoe UI",Arial,sans-serif;background:#eef2f7;color:#1f2937}
        header{display:flex;align-items:center;justify-content:space-between;padding:16px 32px;background:#1e293b;color:#fff}
        header h1{margin:0;font-size:18px} header a{color:#93c5fd;text-decoration:none;font-size:13px}
        main{padding:28px 32px;max-width:1100px;margin:0 auto}
        .card{background:#fff;border-radius:12px;padding:24px;box-shadow:0 6px 20px rgba(15,23,42,.08);margin-bottom:18px}
        .barre{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;margin-bottom:18px}
        table{width:100%;border-collapse:collapse} th,td{padding:10px 12px;text-align:left;border-bottom:1px solid #eef2f7;font-size:14px}
        th{background:#f8fafc;color:#475569;font-size:12px;text-transform:uppercase}
        .bouton{display:inline-block;padding:9px 16px;border-radius:8px;border:0;font-size:14px;font-weight:600;cursor:pointer;text-decoration:none}
        .bouton-principal{background:#2563eb;color:#fff}.bouton-secondaire{background:#e2e8f0;color:#334155}
        .muted{color:#64748b;font-size:13px} input{padding:9px 10px;border:1px solid #d1d5db;border-radius:8px}
        form.inline{display:flex;gap:8px;align-items:center}
    </style>
</head>
<body>
<header><h1>Gestion de Patient</h1><a href="<%= ctx %>/patients">Retour patients</a></header>
<main>
    <div class="card">
        <div class="barre">
            <div>
                <h2 style="margin:0">Consultations - <%= Html.escape(patient.getNomComplet()) %></h2>
                <p class="muted" style="margin:6px 0 0">Patient n°<%= patient.getId() %> (historique medical)</p>
            </div>
            <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
                <form class="inline" method="get" action="<%= ctx %>/consultations">
                    <input type="hidden" name="id" value="<%= patient.getId() %>">
                    <label class="muted">Annee</label>
                    <input type="number" name="annee" min="2000" max="2100" value="<%= annee == null ? "" : annee %>" placeholder="ex: 2026">
                    <button class="bouton bouton-secondaire" type="submit">Filtrer</button>
                </form>
                <% if (medecin) { %>
                <a class="bouton bouton-principal" href="<%= ctx %>/consultations/new?patientId=<%= patient.getId() %>">Nouvelle consultation</a>
                <% } %>
            </div>
        </div>

        <% if (consultations == null || consultations.isEmpty()) { %>
            <p class="muted">Aucune consultation trouvee.</p>
        <% } else { %>
        <table>
            <thead><tr><th>Date</th><th>Medecin</th><th>Etablissement</th><th>Motif</th><th></th></tr></thead>
            <tbody>
            <% for (Consultation c : consultations) { %>
                <tr>
                    <td><%= c.getDateConsultation() == null ? "" : fmt.format(c.getDateConsultation()) %></td>
                    <td><%= Html.escape(c.getMedecinNom()) %></td>
                    <td><%= Html.escape(c.getEtablissementNom()) %></td>
                    <td><%= Html.escape(c.getMotif()) %></td>
                    <td><a class="bouton bouton-secondaire" href="<%= ctx %>/consultations/detail?id=<%= c.getId() %>">Details</a></td>
                </tr>
            <% } %>
            </tbody>
        </table>
        <% } %>
    </div>
</main>
</body>
</html>
