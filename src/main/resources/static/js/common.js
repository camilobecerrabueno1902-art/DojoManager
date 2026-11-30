// La sesión viaja en la cookie HttpOnly JWT_TOKEN: el navegador la envía sola y JS no puede leerla ni borrarla.
// El servidor protege las páginas (/alumno, /instructor, /admin) y los datos del usuario llegan renderizados por Thymeleaf.
function logout(){
  try{['token','rol','nombre'].forEach(k=>localStorage.removeItem(k));}catch(e){}   // restos de la versión anterior
  fetch('/api/auth/logout',{method:'POST',credentials:'same-origin'}).catch(()=>{}).finally(()=>{location.href='/login';});
}
function esc(s){return String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
const MESES=['','Enero','Febrero','Marzo','Abril','Mayo','Junio','Julio','Agosto','Septiembre','Octubre','Noviembre','Diciembre'];
const ETQ={AL_DIA:'Al día',PENDIENTE:'Pendiente',VENCIDA:'Vencida',APROBADO:'Aprobado',REPROBADO:'Reprobado',PRESENTE:'Presente',AUSENTE:'Ausente'};
function tag(e){return `<span class="tag ${esc(e)}">${esc(ETQ[e]||e)}</span>`;}
// Peticiones a /api/**: credentials:'same-origin' hace que el navegador adjunte la cookie JWT_TOKEN. Ante 401/403 se cierra la sesión.
async function api(path,opts={}){
  const r=await fetch(path,{credentials:'same-origin',...opts,headers:{'Content-Type':'application/json',...(opts.headers||{})}});
  if(r.status===401||r.status===403){logout();throw new Error('Sesión expirada');}
  if(!r.ok){const t=await r.json().catch(()=>({}));throw new Error(t.error||'Error en la petición');}
  return r.status===204?null:r.json();
}
function msg(id,text,ok=true){const e=document.getElementById(id);e.textContent=text;e.className='msg '+(ok?'ok':'err');}
