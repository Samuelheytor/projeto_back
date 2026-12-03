package com.ecocuiaba.web;
import com.ecocuiaba.category.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PortalController {
    private final CategoryService categories;
    public PortalController(CategoryService categories) { this.categories = categories; }
    @GetMapping({"", "/"})
    public String home() { return "redirect:/index.html"; }
    @GetMapping("/{page:Default|index|celulares-perifericos|computadores|consumo-consciente|descarte-correto|economia-circular|impactos-ambientais|lixo-eletronico|logistica-reversa|materiais-metais|pilhas-baterias|pontos-coleta|quiz|reciclagem-processo|saude-seguranca|servicos}.html")
    public String page(@PathVariable("page") String page, Model model) {
        if ("servicos".equals(page)) model.addAttribute("categories", categories.getAllCategories());
        return page;
    }
}
