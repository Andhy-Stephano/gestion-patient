package mg.gestion.patient.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.gestion.framework.Controller;
import mg.gestion.framework.HttpMethod;
import mg.gestion.framework.ModelAndView;
import mg.gestion.framework.MySession;
import mg.gestion.framework.RequestParam;
import mg.gestion.framework.UrlMapping;
import mg.gestion.patient.dao.UtilisateurDao;
import mg.gestion.patient.model.Utilisateur;

import java.io.IOException;

/**
 * Sprint 1 : connexion et deconnexion (session geree par le framework).
 */
@Controller
public class AuthController {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    @UrlMapping("/login")
    public ModelAndView formulaire() {
        return new ModelAndView("login");
    }

    @UrlMapping(value = "/login", methode = HttpMethod.POST)
    public ModelAndView connexion(@RequestParam("login") String login,
            @RequestParam("password") String password,
            HttpServletRequest req, HttpServletResponse res, MySession session) throws IOException {
        Utilisateur utilisateur = utilisateurDao.authenticate(login, password);
        if (utilisateur == null) {
            return new ModelAndView("login")
                    .addAttribute("erreur", "Identifiants invalides.")
                    .addAttribute("loginSaisi", login);
        }
        session.setAttribute("user", utilisateur);
        res.sendRedirect(req.getContextPath() + "/patients");
        return null;
    }

    @UrlMapping("/logout")
    public ModelAndView deconnexion(HttpServletRequest req, HttpServletResponse res, MySession session)
            throws IOException {
        session.invalidate();
        res.sendRedirect(req.getContextPath() + "/login");
        return null;
    }
}
