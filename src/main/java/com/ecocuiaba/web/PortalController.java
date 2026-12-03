package com.ecocuiaba.web;

import com.ecocuiaba.category.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class PortalController {
    private final CategoryService categories;
    public PortalController(CategoryService categories) { this.categories = categories; }

    @GetMapping({"", "/"})
    public String home() { return "redirect:/index.html"; }

    @GetMapping({"/Default.html", "/index.html", "/celulares-perifericos.html", "/computadores.html", "/consumo-consciente.html", "/descarte-correto.html", "/economia-circular.html", "/impactos-ambientais.html", "/lixo-eletronico.html", "/logistica-reversa.html", "/materiais-metais.html", "/pilhas-baterias.html", "/pontos-coleta.html", "/quiz.html", "/reciclagem-processo.html", "/saude-seguranca.html", "/servicos.html"})
    public String page(HttpServletRequest request, Model model) {
        String path = request.getServletPath();
        String view = path.substring(1, path.length() - 5);
        if ("servicos".equals(view)) model.addAttribute("categories", categories.getAllCategories());
        return view;
    }
}
