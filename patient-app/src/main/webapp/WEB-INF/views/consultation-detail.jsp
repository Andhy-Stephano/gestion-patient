<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    Map<String,Object> detail = (Map<String,Object>) request.getAttribute("detail");
    Map<String,Object> patient = (Map<String,Object>) detail.get("patient");
    Map<String,Object> medecin = (Map<String,Object>) detail.get("medecin");
    Map<String,Object> etab = (Map<String,Object>) detail.get("etablissement");
    List<Map<String,Object>> parametres = (List<Map<String,Object>>) detail.get("parametres");
    Map<String,Object> ordonnance = (Map<String,Object>) detail.get("ordonnance");
    List<Map<String,Object>> lignes = ordonnance == null ? null : (List<Map<String,Object>>) ordonnance.get("lignes");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detail consultation</title>
    <style>
        *{box-sizing:border-box} body{margin:0;font-family:"Segoe UI",Arial,sans-serif;background:#eef2f7;color:#1f2937}
        header{display:flex;align-items:center;justify-content:space-between;padding:16px 32px;background:#1e293b;color:#fff}
        header h1{margin:0;font-size:18px} header a{color:#93c5fd;text-decoration:none;font-size:13px}
        main{padding:28px 32px;max-width:1000px;margin:0 auto}
        .card{background:#fff;border-radius:12px;padding:24px;box-shadow:0 6px 20px rgba(15,23,42,.08);margin-bottom:18px}
        table{width:100%;border-collapse:collapse} th,td{padding:10px 12px;text-align:left;border-bottom:1px solid #eef2f7;font-size:14px}
        th{background:#f8fafc;color:#475569;font-size:12px;text-transform:uppercase}
        .muted{color:#64748b;font-size:13px} .grid{display:grid;grid-template-columns:repeat(2,1fr);gap:8px 18px}
        .label{font-size:12px;color:#64748b;text-transform:uppercase}
    </style>
</head>
<body>
<header><h1>Gestion de Patient</h1><a href="<%= ctx %>/consultations?id=<%= patient.get("id") %>">Retour consultations</a></header>
<main>
    <div class="card">
        <h2 style="margin:0 0 14px">Consultation n°<%= detail.get("id") %></h2>
        <div class="grid">
            <div><div class="label">Date</div><div><%= Html.escape(String.valueOf(detail.get("dateConsultation")).replace("T"," ")) %></div></div>
            <div><div class="label">Motif</div><div><%= Html.escape(detail.get("motif")) %></div></div>
            <div><div class="label">Patient</div><div><%= Html.escape(patient.get("nomComplet")) %> (n°<%= patient.get("id") %>)</div></div>
            <div><div class="label">Medecin</div><div><%= Html.escape(medecin.get("nomComplet")) %></div></div>
            <div><div class="label">Etablissement</div><div><%= Html.escape(etab.get("nom")) %></div></div>
        </div>
    </div>

    <div class="card">
        <h3 style="margin-top:0">Parametres vitaux</h3>
        <% if (parametres == null || parametres.isEmpty()) { %>
            <p class="muted">Aucun parametre enregistre.</p>
        <% } else { %>
        <table><thead><tr><th>Parametre</th><th>Valeur</th></tr></thead><tbody>
            <% for (Map<String,Object> p : parametres) { %>
            <tr><td><%= Html.escape(p.get("libelle")) %></td><td><%= p.get("valeur") %> <%= Html.escape(p.get("unite")) %></td></tr>
            <% } %>
        </tbody></table>
        <% } %>
    </div>

    <div class="card">
        <h3 style="margin-top:0">Ordonnance</h3>
        <% if (ordonnance == null) { %>
            <p class="muted">Aucune ordonnance.</p>
        <% } else { %>
            <p class="muted"><strong>Notes :</strong> <%= Html.escape(ordonnance.get("notes")) %></p>
            <% if (lignes == null || lignes.isEmpty()) { %>
                <p class="muted">Aucune ligne.</p>
            <% } else { %>
            <table><thead><tr><th>Medicament</th><th>Matin</th><th>Soir</th><th>Duree (jours)</th></tr></thead><tbody>
                <% for (Map<String,Object> l : lignes) { %>
                <tr><td><%= Html.escape(l.get("medicament")) %></td><td><%= l.get("matin") %></td><td><%= l.get("soir") %></td><td><%= l.get("dureeJours") %></td></tr>
                <% } %>
            </tbody></table>
            <% } %>
        <% } %>
    </div>
</main>
</body>
</html>
