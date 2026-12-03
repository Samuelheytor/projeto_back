// RECICLA TEC — JavaScript principal
// Funcionalidades: menu responsivo, dropdowns, barra de leitura, acordeões,
// filtros de materiais, checklist, quiz e botão de voltar ao topo.
document.addEventListener('DOMContentLoaded', () => {
  const toggle = document.querySelector('.menu-toggle');
  const nav = document.querySelector('.site-nav');
  if(toggle && nav){
    toggle.addEventListener('click', () => {
      const open = nav.classList.toggle('open');
      toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
    });
  }

  document.querySelectorAll('.nav-dropdown > button').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.stopPropagation();
      const parent = btn.parentElement;
      document.querySelectorAll('.nav-dropdown.open').forEach(x => { if(x!==parent){x.classList.remove('open');x.querySelector('button')?.setAttribute('aria-expanded','false');} });
      parent.classList.toggle('open');
      btn.setAttribute('aria-expanded', parent.classList.contains('open') ? 'true':'false');
    });
  });
  document.addEventListener('click', () => document.querySelectorAll('.nav-dropdown.open').forEach(x=>{x.classList.remove('open');x.querySelector('button')?.setAttribute('aria-expanded','false');}));

  const progress = document.querySelector('.progress-bar');
  const backTop = document.querySelector('.back-top');
  const updateScroll = () => {
    const h = document.documentElement.scrollHeight - innerHeight;
    const pct = h > 0 ? (scrollY / h) * 100 : 0;
    if(progress) progress.style.width = pct + '%';
    if(backTop) backTop.classList.toggle('show', scrollY > 600);
  };
  addEventListener('scroll', updateScroll, {passive:true}); updateScroll();
  if(backTop) backTop.addEventListener('click',()=>scrollTo({top:0,behavior:'smooth'}));

  document.querySelectorAll('.accordion-btn').forEach(btn => btn.addEventListener('click', () => {
    const item = btn.closest('.accordion-item');
    item.classList.toggle('open');
    btn.setAttribute('aria-expanded', item.classList.contains('open') ? 'true' : 'false');
  }));

  const filters = document.querySelectorAll('.filter-btn');
  if(filters.length){
    filters.forEach(btn => btn.addEventListener('click', () => {
      filters.forEach(b=>b.classList.remove('active')); btn.classList.add('active');
      const cat=btn.dataset.filter;
      document.querySelectorAll('.material-card').forEach(card => card.hidden = !(cat==='todos' || card.dataset.category===cat));
    }));
  }

  document.querySelectorAll('.checklist input[type="checkbox"]').forEach(box => {
    const key='reciclatec-'+(box.id||box.name);
    try{box.checked=localStorage.getItem(key)==='1';}catch(e){/* armazenamento opcional */}
    box.addEventListener('change',()=>{try{localStorage.setItem(key,box.checked?'1':'0');}catch(e){/* armazenamento opcional */}});
  });

  const quiz = document.querySelector('[data-quiz]');
  if(quiz){
    let score=0, answered=0;
    const questions=quiz.querySelectorAll('.question');
    questions.forEach(q=>q.querySelectorAll('.answer').forEach(a=>a.addEventListener('click',()=>{
      if(q.dataset.answered) return;
      q.dataset.answered='1'; answered++;
      const ok=a.dataset.correct==='true'; if(ok) score++;
      a.classList.add(ok?'correct':'wrong');
      if(!ok){ const correct=q.querySelector('[data-correct="true"]'); if(correct) correct.classList.add('correct'); }
      q.querySelectorAll('.answer').forEach(x=>x.disabled=true);
      if(answered===questions.length){
        const res=quiz.querySelector('.quiz-result');
        res.classList.add('show');
        const pct=Math.round((score/questions.length)*100);
        res.innerHTML=`<strong>Resultado: ${score}/${questions.length} (${pct}%)</strong><br>${pct>=80?'Excelente! Você já está pronto para orientar outras pessoas.':pct>=60?'Muito bom! Revise os pontos que errou e tente novamente.':'Vale revisar as páginas do site e refazer o quiz.'}`;
      }
    })));
    const reset=quiz.querySelector('[data-reset-quiz]'); if(reset) reset.addEventListener('click',()=>location.reload());
  }

  document.querySelectorAll('[data-year]').forEach(el=>el.textContent=new Date().getFullYear());
});
