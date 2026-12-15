<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="mg.gestion.patient.model.*" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    List<Medecin> medecins = (List<Medecin>) request.getAttribute("medecins");
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    List<Parametre> parametres = (List<Parametre>) request.getAttribute("parametres");
    List<Medication> medications = (List<Medication>) request.getAttribute("medications");
    Integer patientId = (Integer) request.getAttribute("patientId");
    String erreur = (String) request.getAttribute("erreur");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nouvelle consultation</title>
    <style>
        *{box-sizing:border-box} body{margin:0;font-family:"Segoe UI",Arial,sans-serif;background:#eef2f7;color:#1f2937}
        header{display:flex;align-items:center;justify-content:space-between;padding:16px 32px;background:#1e293b;color:#fff}
        header h1{margin:0;font-size:18px} header a{color:#93c5fd;text-decoration:none;font-size:13px}
        main{padding:28px 32px;max-width:1000px;margin:0 auto}
        .card{background:#fff;border-radius:12px;padding:24px;box-shadow:0 6px 20px rgba(15,23,42,.08);margin-bottom:18px}
        .grid{display:grid;grid-template-columns:repeat(2,1fr);gap:14px}
        label{display:block;font-size:13px;font-weight:600;margin-bottom:6px}
        input,select{width:100%;padding:10px 12px;border:1px solid #d1d5db;border-radius:8px;font-size:14px}
        table{width:100%;border-collapse:collapse} th,td{padding:8px;border-bottom:1px solid #eef2f7;font-size:14px}
        th{background:#f8fafc;text-align:left;font-size:12px;color:#475569;text-transform:uppercase}
        .bouton{padding:10px 18px;border-radius:8px;border:0;font-size:14px;font-weight:600;cursor:pointer;text-decoration:none}
        .bouton-principal{background:#2563eb;color:#fff}.bouton-secondaire{background:#e2e8f0;color:#334155}
        .actions{display:flex;gap:12px;margin-top:18px} .erreur{margin-bottom:18px;padding:10px 12px;border-radius:8px;background:#fef2f2;color:#b91c1c}
        .muted{color:#64748b;font-size:13px}
    </style>
</head>
<body>
<header><h1>Gestion de Patient</h1><a href="<%= ctx %>/patients">Retour patients</a></header>
<main>
<form method="post" action="<%= ctx %>/consultations/save">
    <div class="card">
        <h2 style="margin-top:0">Nouvelle consultation</h2>
        <% if (erreur != null) { %><div class="erreur"><%= Html.escape(erreur) %></div><% } %>
        <div class="grid">
            <div>
                <label>Patient</label>
                <select name="patientId" required>
                    <option value="">-- Choisir --</option>
                    <% for (Patient p : patients) { %>
                    <option value="<%= p.getId() %>" <%= (patientId != null && patientId.equals(p.getId())) ? "selected" : "" %>><%= p.getId() %> - <%= Html.escape(p.getNomComplet()) %></option>
                    <% } %>
                </select>
            </div>
            <div>
                <label>Medecin</label>
                <select name="medecinId" required>
                    <option value="">-- Choisir --</option>
                    <% for (Medecin m : medecins) { %>
                    <option value="<%= m.getId() %>"><%= Html.escape(m.getNomComplet()) %> (<%= Html.escape(m.getSpecialite()) %>)</option>
                    <% } %>
                </select>
            </div>
            <div>
                <label>Etablissement</label>
                <select name="etablissementId" required>
                    <option value="">-- Choisir --</option>
                    <% for (Etablissement e : etablissements) { %>
                    <option value="<%= e.getId() %>"><%= Html.escape(e.getNom()) %></option>
                    <% } %>
                </select>
            </div>
            <div>
                <label>Date et heure</label>
                <input type="datetime-local" name="dateConsultation" required>
            </div>
            <div style="grid-column:1/-1">
                <label>Motif</label>
                <input type="text" name="motif" placeholder="Ex: fievre, controle...">
            </div>
        </div>
    </div>

    <div class="card">
        <h3 style="margin-top:0">Parametres vitaux</h3>
        <p class="muted">Renseigner les mesures prises (laisser vide si non mesure). Tension = systolique + diastolique.</p>
        <div class="grid">
            <% for (Parametre p : parametres) { %>
            <div>
                <label><%= Html.escape(p.getLibelle()) %> <% if (p.getUnite()!=null && !p.getUnite().isEmpty()) { %>(<%= Html.escape(p.getUnite()) %>)<% } %></label>
                <input type="number" step="0.01" name="param_<%= p.getId() %>" placeholder="valeur">
            </div>
            <% } %>
        </div>
    </div>

    <div class="card">
        <h3 style="margin-top:0">Ordonnance</h3>
        <label>Notes</label>
        <input type="text" name="notes" placeholder="Ex: repos, hydratation..." style="margin-bottom:14px">
        <table>
            <thead><tr><th>Medicament</th><th>Matin</th><th>Soir</th><th>Duree (jours)</th></tr></thead>
            <tbody>
            <% for (int i = 0; i < 3; i++) { %>
            <tr>
                <td>
                    <select name="medicationId">
                        <option value="">-- Aucun --</option>
                        <% for (Medication m : medications) { %>
                        <option value="<%= m.getId() %>"><%= Html.escape(m.getLibelle()) %></option>
                        <% } %>
                    </select>
                </td>
                <td><input type="number" min="0" name="matin" value="0"></td>
                <td><input type="number" min="0" name="soir" value="0"></td>
                <td><input type="number" min="0" name="dureeJours" value="0"></td>
            </tr>
            <% } %>
            </tbody>
        </table>
        <p class="muted">Posologie simplifiee : nombre le matin, le soir, et duree en jours.</p>
        <div class="actions">
            <button type="submit" class="bouton bouton-principal">Enregistrer</button>
            <a class="bouton bouton-secondaire" href="<%= ctx %>/patients">Annuler</a>
        </div>
    </div>
</form>
</main>
</body>
</html>
