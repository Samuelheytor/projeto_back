package br.edu.reciclatec.controller;
import br.edu.reciclatec.service.QuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@Controller
public class QuizController {
 private final QuizService service;
 public QuizController(QuizService service){this.service=service;}
 @GetMapping({"/quiz","/quiz.html"}) public String quiz(Model m){m.addAttribute("questoes",service.questoes());return "quiz";}
 @PostMapping("/quiz") public String enviar(@RequestParam Map<String,String> dados,Model m){
 m.addAttribute("questoes",service.questoes());
 try{List<Integer> respostas=new ArrayList<>();for(int i=0;i<service.questoes().size();i++)respostas.add(Integer.parseInt(dados.get("q"+i)));m.addAttribute("resultado",service.corrigir(respostas));}
 catch(IllegalArgumentException e){m.addAttribute("erro","Responda todas as questões com alternativas válidas.");}
 return "quiz";
 }
}
