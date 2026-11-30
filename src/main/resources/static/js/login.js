// Login: el servidor deja el JWT en la cookie HttpOnly JWT_TOKEN; aquí solo se usa el rol para redirigir.
async function login(){
  try{
    const r=await fetch('/api/auth/login',{method:'POST',credentials:'same-origin',headers:{'Content-Type':'application/json'},
      body:JSON.stringify({username:document.getElementById('u').value.trim(),password:document.getElementById('p').value})});
    const d=await r.json();
    if(!r.ok)throw new Error(d.error||'No se pudo ingresar');
    location.href={INSTRUCTOR:'/instructor',ALUMNO:'/alumno',ADMIN:'/admin'}[d.rol]||'/login';   // redirección por rol
  }catch(e){msg('m',e.message,false);}
}
document.getElementById('btn').onclick=login;
document.getElementById('p').addEventListener('keydown',e=>{if(e.key==='Enter')login();});
