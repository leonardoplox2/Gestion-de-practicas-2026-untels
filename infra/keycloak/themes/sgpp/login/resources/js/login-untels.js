// Login UNTELS: mirada de la llama, mostrar contraseña y constelaciones animadas (sin dependencias).
(function () {
  var mascota = document.getElementById('mascota');
  var pupilas = document.getElementById('pupilas');
  var clave = document.getElementById('password');
  var ver = document.getElementById('ver-clave');
  var quieto = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // La llama sigue el cursor con la mirada.
  document.addEventListener('mousemove', function (e) {
    if (!mascota || mascota.classList.contains('tapado')) return;
    var r = mascota.getBoundingClientRect();
    var dx = e.clientX - (r.left + r.width / 2), dy = e.clientY - (r.top + r.height * 0.55);
    var d = Math.max(1, Math.hypot(dx, dy)), m = Math.min(3, d / 50);
    pupilas.setAttribute('transform', 'translate(' + (dx / d * m).toFixed(1) + ' ' + (dy / d * m).toFixed(1) + ')');
  });

  // Al escribir la contraseña cierra los ojos; si la muestras, espía con un ojo.
  function actualizar() {
    var enClave = document.activeElement === clave;
    var visible = clave && clave.type === 'text';
    mascota.classList.toggle('tapado', enClave && !visible);
    mascota.classList.toggle('espiando', enClave && visible);
  }
  // Candado: abierto mientras la contraseña está vacía; se cierra con un "clic" al escribir.
  var candado = document.getElementById('candado');
  function candadoSegunClave() {
    var cerrar = clave.value.length > 0;
    if (cerrar && candado.classList.contains('abierto')) {
      candado.classList.remove('clic'); void candado.getBoundingClientRect(); candado.classList.add('clic');
    }
    candado.classList.toggle('abierto', !cerrar);
  }
  if (clave && candado) {
    candadoSegunClave();
    clave.addEventListener('input', candadoSegunClave);
  }
  if (clave) {
    clave.addEventListener('focus', actualizar);
    clave.addEventListener('blur', function () { setTimeout(actualizar, 0); });
  }
  if (ver) {
    ver.addEventListener('mousedown', function (e) { e.preventDefault(); });
    ver.addEventListener('click', function () {
      clave.type = clave.type === 'password' ? 'text' : 'password';
      ver.classList.toggle('visible', clave.type === 'text');
      ver.setAttribute('aria-label', clave.type === 'text' ? 'Ocultar contraseña' : 'Mostrar contraseña');
      clave.focus();
      actualizar();
    });
  }

  // Títulos: se parten en letras para animarlas una por una.
  [['.lu h1', 0.97], ['.lu-texto h2', 1.25]].forEach(function (par) {
    var t = document.querySelector(par[0]);
    if (!t) return;
    var letras = Array.from(t.textContent);
    t.setAttribute('aria-label', t.textContent);
    t.textContent = '';
    letras.forEach(function (c, i) {
      var l = document.createElement('span');
      // Dos capas: la de afuera cae al cargar y la de adentro hace la ola, así no se pisan.
      var dentro = document.createElement('span');
      dentro.className = 'letra-ola'; dentro.textContent = c; dentro.style.setProperty('--n', i);
      l.className = 'letra'; l.appendChild(dentro); l.setAttribute('aria-hidden', 'true');
      l.style.animationDelay = (par[1] + i * 0.05) + 's';
      t.appendChild(l);
    });
  });

  // Botón: onda donde se hace clic y estado de carga al enviar.
  var boton = document.getElementById('kc-login');
  if (boton) {
    boton.addEventListener('pointerdown', function (e) {
      var r = boton.getBoundingClientRect(), d = Math.max(r.width, r.height);
      var o = document.createElement('span');
      o.className = 'onda';
      o.style.cssText = 'width:' + d + 'px;height:' + d + 'px;left:' + (e.clientX - r.left - d / 2) + 'px;top:' + (e.clientY - r.top - d / 2) + 'px';
      boton.appendChild(o);
      setTimeout(function () { o.remove(); }, 650);
    });
    boton.form.addEventListener('submit', function () {
      boton.classList.add('cargando');
      boton.querySelector('.texto').textContent = 'Ingresando…';
    });
  }

  // Constelaciones: estrellas que se mueven despacio y se unen con líneas cuando están cerca.
  var lienzo = document.getElementById('constelaciones');
  if (!lienzo || getComputedStyle(lienzo.parentElement).display === 'none') return;
  var ctx = lienzo.getContext('2d'), estrellas = [], ancho, alto, escala = Math.min(window.devicePixelRatio || 1, 1.5);
  function medir() {
    ancho = lienzo.clientWidth; alto = lienzo.clientHeight;
    lienzo.width = ancho * escala; lienzo.height = alto * escala;
    ctx.setTransform(escala, 0, 0, escala, 0, 0);
    var n = Math.min(60, Math.round(ancho * alto / 9000));
    estrellas = Array.from({ length: n }, function () {
      return { x: Math.random() * ancho, y: Math.random() * alto, vx: (Math.random() - 0.5) * 0.25,
               vy: (Math.random() - 0.5) * 0.25, r: Math.random() * 1.6 + 0.6, dorada: Math.random() < 0.18 };
    });
  }
  function dibujar() {
    ctx.clearRect(0, 0, ancho, alto);
    for (var i = 0; i < estrellas.length; i++) {
      var a = estrellas[i];
      for (var j = i + 1; j < estrellas.length; j++) {
        var b = estrellas[j], d = Math.hypot(a.x - b.x, a.y - b.y);
        if (d < 110) {
          ctx.strokeStyle = 'rgba(255,255,255,' + (0.28 * (1 - d / 110)).toFixed(3) + ')';
          ctx.lineWidth = 0.8; ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke();
        }
      }
    }
    estrellas.forEach(function (s) {
      ctx.fillStyle = s.dorada ? '#f1c75b' : 'rgba(255,255,255,0.85)';
      ctx.beginPath(); ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2); ctx.fill();
      if (quieto) return;
      s.x += s.vx; s.y += s.vy;
      if (s.x < 0 || s.x > ancho) s.vx *= -1;
      if (s.y < 0 || s.y > alto) s.vy *= -1;
    });
    if (!quieto) requestAnimationFrame(dibujar);
  }
  window.addEventListener('resize', function () { medir(); if (quieto) dibujar(); });
  medir(); dibujar();
})();
