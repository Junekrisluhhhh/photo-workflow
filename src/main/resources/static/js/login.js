function togglePassword(){
    const pw = document.getElementById('password');
    const btn = document.querySelector('.pw-toggle');
    if(!pw) return;
    if(pw.type==='password'){ 
        pw.type='text'; 
        btn.textContent='Hide'; 
        btn.setAttribute('aria-pressed', 'true');
    }
    else{ 
        pw.type='password'; 
        btn.textContent='Show'; 
        btn.setAttribute('aria-pressed', 'false');
    }
}

document.addEventListener('DOMContentLoaded', function(){
    const u = document.getElementById('username');
    if(u){ u.focus(); }
    const announce = document.getElementById('announce');
    if(announce){ 
        announce.textContent = 'Sign in form loaded. Username field is focused.'; 
        setTimeout(()=>announce.textContent='',2000); 
    }
});
