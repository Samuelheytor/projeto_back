'use strict';
document.addEventListener('DOMContentLoaded',()=>{
 const $=id=>document.getElementById(id);
 const base=new URL(document.querySelector('meta[name="reciclatec-api"]')?.content || '/api/',location.origin);
 if(!base.pathname.endsWith('/')) base.pathname+='/';
 let session=null, categories=[];
 const roles=()=>session?.roles||[];
 const has=r=>roles().some(x=>x===r||x==='ROLE_'+r);
 const msg=(el,t)=>{if(el)el.textContent=t;};
 async function api(path,method='GET',data){
  const headers={Accept:'application/json'};
  if(data!==undefined)headers['Content-Type']='application/json';
  if(session?.accessToken)headers.Authorization='Bearer '+session.accessToken;
  const response=await fetch(new URL(path.replace(/^\//,''),base),{method,headers,body:data===undefined?undefined:JSON.stringify(data)});
  if(response.status===401&&session){session=null;renderSession();throw Error('Sessão encerrada. Entre novamente.');}
  let payload;try{payload=await response.json();}catch{throw Error('Resposta inválida do servidor ('+response.status+').');}
  if(!response.ok||payload.success===false){if(response.status===401&&session){session=null;renderSession();}throw Error([payload.message||'Erro HTTP '+response.status,...Object.entries(payload.validationErrors||{}).map(([k,v])=>k+': '+v)].join('\n'));}
  return payload.data;
 }
 const status={REQUESTED:'Solicitada',ACCEPTED:'Aceita',IN_PROGRESS:'Em andamento',COMPLETED:'Concluída',CANCELLED:'Cancelada'};
 const show=(id,visible)=>{$(id).hidden=!visible;};
 function renderSession(){
  show('session',!!session);show('guest',!session);show('company-register',!session);
  msg($('session-name'),session?'Olá, '+session.fullName:'');
  show('citizen-area',has('CITIZEN'));show('orders-area',has('CITIZEN')||has('COMPANY'));show('admin-area',has('ADMIN'));
  $('orders').replaceChildren();$('admin-results').replaceChildren();$('reports').replaceChildren();
 }
 function values(form){const d=Object.fromEntries(new FormData(form));for(const key of ['latitude','longitude','radiusKm','serviceRadiusKm','categoryId','weightKg','quantity','score']){if(key in d){if(d[key]==='')delete d[key];else d[key]=Number(d[key]);}}if(form.elements.categoryIds)d.categoryIds=Array.from(form.elements.categoryIds.selectedOptions,o=>Number(o.value));if(d.preferredDate)d.preferredDate=new Date(d.preferredDate).toISOString();else delete d.preferredDate;return d;}
 function bind(id,fn){const form=$(id);form.addEventListener('submit',async e=>{e.preventDefault();if(!form.reportValidity())return;const button=form.querySelector('[type=submit]'),out=form.querySelector('.form-message');button.disabled=true;msg(out,'Processando…');try{await fn(values(form));msg(out,'Operação concluída.');}catch(err){msg(out,err.message||'Falha na comunicação.');}finally{button.disabled=false;}});}
 function authenticate(path){return async data=>{const result=await api(path,'POST',data);if(!result?.accessToken)throw Error('Token ausente na resposta.');session=result;renderSession();document.querySelectorAll('input[type=password]').forEach(x=>x.value='');if(has('CITIZEN')||has('COMPANY'))loadOrders();if(has('ADMIN')){loadAdmin();loadReports();}};}
 bind('login',authenticate('auth/login'));bind('citizen',authenticate('auth/register/citizen'));bind('company',async data=>{if(data.licenseExpiryDate<data.licenseIssueDate)throw Error('A validade deve ser posterior à emissão.');await authenticate('auth/register/company')(data);});
 $('logout').addEventListener('click',()=>{session=null;renderSession();document.querySelectorAll('input[type=password]').forEach(x=>x.value='');});
 document.querySelectorAll('[data-location]').forEach(button=>button.addEventListener('click',()=>{const form=button.closest('form');if(!navigator.geolocation){msg(form.querySelector('.form-message'),'Geolocalização indisponível. Informe as coordenadas.');return;}navigator.geolocation.getCurrentPosition(p=>{form.elements.latitude.value=p.coords.latitude;form.elements.longitude.value=p.coords.longitude;},()=>msg(form.querySelector('.form-message'),'Localização não autorizada ou indisponível. Informe as coordenadas.'));}));
 function element(tag,text){const el=document.createElement(tag);if(text!==undefined)el.textContent=text;return el;}
 function card(target,title,lines){const el=element('article');el.className='service-result';el.append(element('h3',title));lines.forEach(x=>el.append(element('p',x)));target.append(el);return el;}
 bind('nearby',async data=>{const target=$('nearby-results');target.replaceChildren();const result=await api('companies/nearby?'+new URLSearchParams(data));if(!result?.length)msg(target,'Nenhuma empresa encontrada.');else result.forEach(c=>card(target,c.tradeName||c.corporateName,[c.address||'',(c.categories||[]).map(x=>x.name).join(', ')]));});
 bind('order',async data=>{await api('collection-orders','POST',data);await loadOrders();});
 function action(target,label,fn,out){const button=element('button',label);button.type='button';button.addEventListener('click',async()=>{button.disabled=true;try{await fn();}catch(e){msg(out,e.message);}finally{button.disabled=false;}});target.append(button);}
 function actionForm(target,fields,label,fn,out){const form=element('form');for(const [name,title,type,min,max,step,required] of fields){const l=element('label',title),i=element('input');i.name=name;i.type=type;if(min!==null)i.min=min;if(max!==null)i.max=max;if(step)i.step=step;i.required=required;l.append(i);form.append(l);}const b=element('button',label);b.type='submit';form.append(b);form.addEventListener('submit',async e=>{e.preventDefault();b.disabled=true;try{await fn(values(form));}catch(err){msg(out,err.message);}finally{b.disabled=false;}});target.append(form);}
 async function loadOrders(){const out=$('orders-status'),target=$('orders');msg(out,'Carregando…');try{const orders=await api(has('COMPANY')?'collection-orders/company/me':'collection-orders/me');target.replaceChildren();msg(out,orders.length?'':'Nenhuma solicitação.');for(const o of orders){const c=card(target,'Solicitação #'+o.id,[status[o.status]||o.status,o.category?.name||'',o.pickupAddress||'',o.company?.tradeName||o.company?.corporateName||'Empresa ainda não atribuída']);const act=(name,method='PUT',data)=>api('collection-orders/'+o.id+'/'+name,method,data).then(loadOrders);if(has('CITIZEN')&&['REQUESTED','ACCEPTED','IN_PROGRESS'].includes(o.status))action(c,'Cancelar',()=>act('cancel'),out);if(has('CITIZEN')&&o.status==='COMPLETED'&&!o.rating)actionForm(c,[['score','Nota (1 a 5)','number',1,5,1,true],['comment','Comentário','text',null,null,null,false]],'Avaliar',d=>act('rating','POST',d),out);if(has('COMPANY')&&o.status==='REQUESTED'){action(c,'Aceitar',()=>act('accept'),out);action(c,'Recusar',()=>act('reject'),out);}if(has('COMPANY')&&o.status==='ACCEPTED')action(c,'Iniciar',()=>act('start'),out);if(has('COMPANY')&&o.status==='IN_PROGRESS')actionForm(c,[['weightKg','Peso (kg)','number',0.001,null,0.001,true],['quantity','Quantidade','number',1,null,1,true]],'Finalizar',d=>act('complete','PUT',d),out);}}catch(e){msg(out,e.message);}}
 async function loadAdmin(){const out=$('admin-status'),target=$('admin-results');try{const result=await api('admin/companies?size=100');target.replaceChildren();msg(out,result.content.length?'':'Nenhuma empresa.');for(const c of result.content){const el=card(target,c.corporateName,[c.status,c.address||'']);const act=(name,query='')=>api('admin/companies/'+c.id+'/'+name+query,'PUT').then(loadAdmin);if(c.status==='PENDING_APPROVAL'){action(el,'Aprovar',()=>act('approve'),out);actionForm(el,[['reason','Motivo da recusa','text',null,null,null,true]],'Recusar',d=>act('reject','?'+new URLSearchParams(d)),out);}if(c.status==='APPROVED')action(el,'Suspender',()=>act('suspend'),out);}}catch(e){msg(out,e.message);}}
 async function loadReports(){
  const out=$('reports-status'),target=$('reports');target.replaceChildren();msg(out,'Carregando relatórios…');
  const types=[['orders-by-status','Solicitações por situação'],['waste-by-category','Peso coletado por categoria (kg)'],['waste-by-company','Peso coletado por empresa (kg)'],['collection-efficiency','Tempo médio das coletas concluídas']];
  try{for(const [path,title] of types){const r=await api('admin/reports/'+path);if(!has('ADMIN'))return;const lines=Object.entries(r.data||{}).map(([k,v])=>{const name=status[k]||({completedOrders:'Coletas concluídas',averageHours:'Tempo médio (horas)'})[k]||k;return name+': '+(v===null?'Sem dados':typeof v==='number'?v.toLocaleString('pt-BR',{maximumFractionDigits:3}):String(v));});card(target,title,lines.length?lines:['Sem dados']);}msg(out,'');}catch(e){msg(out,e.message);}
 }
 $('reload-reports').addEventListener('click',loadReports);
 $('reload-orders').addEventListener('click',loadOrders);$('reload-admin').addEventListener('click',loadAdmin);
 renderSession();api('categories').then(data=>{categories=data||[];document.querySelectorAll('[data-categories]').forEach(select=>categories.forEach(c=>{if(Array.from(select.options).some(o=>o.value===String(c.id)))return;const option=element('option',c.name);option.value=c.id;select.append(option);}));msg($('api-status'),categories.length?'API conectada.':'API conectada, mas não há categorias cadastradas.');}).catch(()=>msg($('api-status'),'API indisponível. Verifique se o servidor está iniciado e se a interface está sendo servida na mesma origem.'));
});