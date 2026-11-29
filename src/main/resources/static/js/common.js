function token(){return localStorage.getItem('token');}
function logout(){localStorage.clear();location.href='/index.html';}
function guard(rol){if(!token()||localStorage.getItem('rol')!==rol)logout();}
function esc(s){return String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
const MESES=['','Enero','Febrero','Marzo','Abril','Mayo','Junio','Julio','Agosto','Septiembre','Octubre','Noviembre','Diciembre'];
const ETQ={AL_DIA:'Al día',PENDIENTE:'Pendiente',VENCIDA:'Vencida',APROBADO:'Aprobado',REPROBADO:'Reprobado',PRESENTE:'Presente',AUSENTE:'Ausente'};
function tag(e){return `<span class="tag ${esc(e)}">${esc(ETQ[e]||e)}</span>`;}
// Todas las peticiones a endpoints protegidos envían: Authorization: Bearer <token>
async function api(path,opts={}){
  const r=await fetch(path,{...opts,headers:{'Content-Type':'application/json','Authorization':'Bearer '+token(),...(opts.headers||{})}});
  if(r.status===401||r.status===403){logout();throw new Error('Sesión expirada');}
  if(!r.ok){const t=await r.json().catch(()=>({}));throw new Error(t.error||'Error en la petición');}
  return r.status===204?null:r.json();
}
function msg(id,text,ok=true){const e=document.getElementById(id);e.textContent=text;e.className='msg '+(ok?'ok':'err');}
