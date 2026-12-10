<#-- Página de inicio de sesión propia de la UNTELS (diseño de dos paneles, mascota y constelaciones). -->
<#-- Solo reemplaza login.ftl; las demás pantallas de Keycloak siguen usando el tema keycloak.v2 + sgpp.css. -->
<!DOCTYPE html>
<html lang="${(locale.currentLanguageTag)!'es'}">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="color-scheme" content="light">
  <title>Iniciar sesión · Sistema de Gestión de Prácticas UNTELS</title>
  <link rel="icon" href="${url.resourcesPath}/img/escudo-untels.png">
  <link rel="stylesheet" href="${url.resourcesPath}/css/login-untels.css">
</head>
<body>
<div class="lu-cortina" aria-hidden="true"><div class="arriba"></div><div class="abajo"></div></div>
<main class="lu">
  <section class="lu-formulario">
    <img class="lu-logo" src="${url.resourcesPath}/img/logo-untels.png" alt="Universidad Nacional Tecnológica de Lima Sur">

    <h1>¡Hola!</h1>
    <p class="lu-sub">Inicia sesión con tu cuenta del sistema</p>

    <#-- Mascota: una llama que sigue el cursor con la mirada y cierra los ojos al escribir la contraseña. -->
    <svg class="lu-llama" id="mascota" viewBox="0 0 120 110" aria-hidden="true">
      <path class="oreja" d="M36 30 C30 14 32 4 38 2 C44 6 46 18 44 32 Z"/>
      <path class="oreja" d="M84 30 C90 14 88 4 82 2 C76 6 74 18 76 32 Z"/>
      <path class="oreja-dentro" d="M38 26 C35 16 36 9 38.5 7 C41 10 42 18 41.5 27 Z"/>
      <path class="oreja-dentro" d="M82 26 C85 16 84 9 81.5 7 C79 10 78 18 78.5 27 Z"/>
      <path class="pompon" d="M82 2 C86 -2 92 0 90 5 C94 6 92 12 87 10 C85 13 80 11 81 7 Z"/>
      <path class="cuello" d="M38 110 C36 90 40 76 46 70 L74 70 C80 76 84 90 82 110 Z"/>
      <path class="cabeza" d="M30 48 C30 30 42 22 60 22 C78 22 90 30 90 48 C90 66 78 76 60 76 C42 76 30 66 30 48 Z"/>
      <path class="flequillo" d="M44 26 C48 16 54 20 56 14 C60 20 64 14 68 20 C72 16 76 22 76 28 C68 30 52 30 44 26 Z"/>
      <ellipse class="hocico" cx="60" cy="62" rx="15" ry="11"/>
      <path class="nariz" d="M55 58 Q60 61 65 58"/>
      <path class="boca" d="M54 66 Q60 70 66 66"/>
      <circle class="ojo" cx="46" cy="46" r="7.5"/><circle class="ojo" cx="74" cy="46" r="7.5"/>
      <g id="pupilas">
        <circle class="pupila" cx="46" cy="46" r="4.2"/><circle class="pupila" cx="74" cy="46" r="4.2"/>
        <circle class="brillo" cx="47.5" cy="44.3" r="1.3"/><circle class="brillo" cx="75.5" cy="44.3" r="1.3"/>
      </g>
      <rect class="parpado izquierdo" x="37.5" y="37.5" width="17" height="17" rx="8.5"/>
      <rect class="parpado derecho" x="65.5" y="37.5" width="17" height="17" rx="8.5"/>
      <path class="pestanas izquierdo" d="M40 53 Q46 56 52 53"/><path class="pestanas derecho" d="M68 53 Q74 56 80 53"/>
      <circle class="mejilla" cx="38" cy="58" r="4"/><circle class="mejilla" cx="82" cy="58" r="4"/>
      <path class="chalina" d="M42 78 L78 78 L76 88 L44 88 Z"/>
      <path class="chalina-franja" d="M43 82 L77 82"/>
    </svg>

    <#if message?has_content && !messagesPerField.existsError('username','password') && (message.type != 'warning' || !isAppInitiatedAction??)>
      <p class="lu-mensaje lu-${message.type}" role="alert">${kcSanitize(message.summary)?no_esc}</p>
    </#if>

    <form id="kc-form-login" action="${url.loginAction}" method="post" onsubmit="login.disabled = true; return true;" novalidate>
      <#if usernameHidden??>
        <p class="lu-usuario-fijo">${auth.attemptedUsername}
          <a href="${url.loginRestartFlowUrl}">Cambiar</a></p>
      <#else>
        <label class="lu-campo">
          <span class="lu-icono" aria-hidden="true">
            <svg class="ic-usuario" viewBox="0 0 24 24"><circle class="cabeza" cx="12" cy="8" r="4"/><path class="hombros" d="M4 20c0-4 4-6 8-6s8 2 8 6"/></svg>
          </span>
          <input id="username" name="username" type="text" value="${(login.username!'')}" placeholder="Usuario o correo"
                 autocomplete="username" autofocus aria-label="Usuario o correo"
                 <#if messagesPerField.existsError('username','password')>aria-invalid="true"</#if>>
        </label>
      </#if>

      <label class="lu-campo">
        <span class="lu-icono" aria-hidden="true">
          <svg class="ic-candado" id="candado" viewBox="0 0 24 24"><path class="arco" d="M8 11V8a4 4 0 018 0v3"/><rect class="cuerpo" x="5.5" y="11" width="13" height="9.5" rx="2"/><circle class="hueco" cx="12" cy="15.7" r="1.2"/></svg>
        </span>
        <input id="password" name="password" type="password" placeholder="Contraseña" autocomplete="current-password"
               aria-label="Contraseña" <#if usernameHidden??>autofocus</#if>
               <#if messagesPerField.existsError('username','password')>aria-invalid="true"</#if>>
        <button type="button" class="lu-ver" id="ver-clave" aria-label="Mostrar contraseña">
          <svg class="ic-ojo" viewBox="0 0 24 24"><g class="globo"><path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle class="iris" cx="12" cy="12" r="3"/></g><path class="tachado" d="M4 4l16 16"/></svg>
        </button>
      </label>

      <#if messagesPerField.existsError('username','password')>
        <p class="lu-error" role="alert">${kcSanitize(messagesPerField.getFirstError('username','password'))?no_esc}</p>
      </#if>

      <div class="lu-opciones">
        <#if realm.rememberMe && !usernameHidden??>
          <label class="lu-recordar"><input type="checkbox" name="rememberMe" <#if login.rememberMe??>checked</#if>> Recordarme</label>
        <#else><span></span></#if>
        <#if realm.resetPasswordAllowed>
          <a href="${url.loginResetCredentialsUrl}">¿Olvidaste tu contraseña?</a>
        </#if>
      </div>

      <input type="hidden" id="id-hidden-input" name="credentialId" <#if auth.selectedCredential?has_content>value="${auth.selectedCredential}"</#if>>
      <button class="lu-boton" name="login" id="kc-login" type="submit"><span class="texto">Ingresar</span></button>
    </form>

    <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
      <p class="lu-registro">¿No tienes cuenta? <a href="${url.registrationUrl}">Crear cuenta</a></p>
    <#else>
      <p class="lu-registro">Las cuentas las entrega la universidad.</p>
    </#if>
  </section>

  <section class="lu-bienvenida" aria-hidden="true">
    <canvas id="constelaciones"></canvas>
    <svg class="lu-ola" viewBox="0 0 120 800" preserveAspectRatio="none">
      <path d="M0 0 H70 C40 60 95 110 60 170 C25 230 100 280 62 350 C30 410 98 460 60 530 C25 595 95 650 58 720 C40 755 60 780 70 800 H0 Z"/>
    </svg>
    <div class="lu-texto">
      <img src="${url.resourcesPath}/img/escudo-untels.png" alt="">
      <h2>¡Bienvenido!</h2>
      <p>Sistema de Gestión de Prácticas Preprofesionales de la Facultad de Ingeniería.
        Presenta tu informe final y sigue su revisión con apoyo de inteligencia artificial.</p>
    </div>
  </section>
</main>
<script src="${url.resourcesPath}/js/login-untels.js"></script>
</body>
</html>
