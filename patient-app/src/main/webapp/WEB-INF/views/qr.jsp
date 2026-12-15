<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="mg.gestion.patient.model.Patient" %>
<%@ page import="mg.gestion.patient.model.Utilisateur" %>
<%@ page import="mg.gestion.patient.util.Html" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    Utilisateur utilisateur = (Utilisateur) request.getAttribute("utilisateur");
    Boolean qrExiste = (Boolean) request.getAttribute("qrExiste");
    boolean existe = qrExiste != null && qrExiste;
    DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>QR Patient - Gestion de Patient</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: "Segoe UI", Arial, sans-serif; background: #eef2f7; color: #1f2937; }
        header { display: flex; align-items: center; justify-content: space-between; padding: 16px 32px; background: #1e293b; color: #fff; }
        header h1 { margin: 0; font-size: 18px; }
        header a { color: #93c5fd; text-decoration: none; font-size: 13px; }
        main { padding: 28px 32px; max-width: 900px; margin: 0 auto; }
        .card { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 6px 20px rgba(15,23,42,.08); margin-bottom: 18px; }
        .grid { display: grid; grid-template-columns: 1fr 280px; gap: 24px; align-items: start; }
        dt { font-size: 12px; color: #64748b; text-transform: uppercase; margin-top: 10px; }
        dd { margin: 4px 0 0; font-size: 15px; font-weight: 600; }
        .qr img { border: 1px solid #e5e7eb; border-radius: 8px; padding: 8px; background: #fff; max-width: 100%; height: auto; }
        .muted { color: #64748b; font-size: 13px; }
        .actions { margin-top: 16px; display: flex; gap: 10px; flex-wrap: wrap; }
        .bouton { display: inline-block; padding: 9px 16px; border-radius: 8px; font-size: 14px; font-weight: 600; text-decoration: none; }
        .bouton-principal { background: #2563eb; color: #fff; }
        .bouton-secondaire { background: #e2e8f0; color: #334155; }
        .alerte { padding: 12px; border-radius: 8px; background: #fef3c7; color: #92400e; }
    </style>
</head>
<body>
<header>
    <h1>Gestion de Patient</h1>
    <a href="<%= ctx %>/patients">Retour a la liste</a>
</header>
<main>
    <div class="card">
        <div class="grid">
            <div>
                <h2 style="margin:0 0 8px">Dossier patient n&deg;<%= patient.getId() %></h2>
                <p style="margin:0 0 16px; font-size:20px; font-weight:700;"><%= Html.escape(patient.getNomComplet()) %></p>
                <dl>
                    <dt>Sexe</dt><dd><%= "M".equals(patient.getSexe()) ? "Masculin" : "Feminin" %></dd>
                    <dt>Date de naissance</dt><dd><%= patient.getDateNaissance() == null ? "" : formatDate.format(patient.getDateNaissance()) %></dd>
                    <dt>Telephone</dt><dd><%= Html.escape(patient.getTelephone()) %></dd>
                    <dt>Adresse</dt><dd><%= Html.escape(patient.getAdresse()) %></dd>
                </dl>
                <div class="actions">
                    <a class="bouton bouton-secondaire" href="<%= ctx %>/patients">Retour</a>
                    <% if (utilisateur != null && "MEDECIN".equalsIgnoreCase(utilisateur.getRole())) { %>
                    <a class="bouton bouton-principal" href="<%= ctx %>/patients/edit?id=<%= patient.getId() %>">Modifier</a>
                    <% } %>
                </div>
            </div>
            <div class="qr">
                <h3 style="margin-top:0">QR code</h3>
                <% if (existe) { %>
                    <img src="<%= ctx %>/patients/qr-image?id=<%= patient.getId() %>" alt="QR patient <%= patient.getId() %>" width="240" height="240">
                    <p class="muted">Scannez ce QR avec un telephone : la fiche s'affiche hors ligne (sans connexion).</p>
                    <p><a class="bouton bouton-secondaire" href="<%= ctx %>/patients/qr-image?id=<%= patient.getId() %>" target="_blank">Ouvrir l'image</a></p>
                <% } else { %>
                    <div class="alerte">QR code pas encore genere. Lancez <code>consume.bat</code> (RabbitMQ) ou <code>run.bat</code> pour le generer.</div>
                <% } %>
            </div>
        </div>
    </div>
</main>
</body>
</html>
