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
<main class="lu">
  <section class="lu-formulario">
    <img class="lu-logo" src="${url.resourcesPath}/img/logo-untels.png" alt="Universidad Nacional Tecnológica de Lima Sur">

    <h1>¡Hola!</h1>
    <p class="lu-sub">Inicia sesión con tu cuenta del sistema</p>

    <#-- Mascota: un búho que sigue el cursor con la mirada y se tapa los ojos al escribir la contraseña. -->
    <svg class="lu-buho" id="buho" viewBox="0 0 120 100" aria-hidden="true">
      <path class="cuerpo" d="M22 100 C18 62 30 30 60 30 C90 30 102 62 98 100 Z"/>
      <path class="oreja" d="M34 40 L28 18 L48 33 Z"/><path class="oreja" d="M86 40 L92 18 L72 33 Z"/>
      <circle class="ojo" cx="44" cy="55" r="15"/><circle class="ojo" cx="76" cy="55" r="15"/>
      <g id="pupilas">
        <circle class="pupila" cx="44" cy="55" r="6.5"/><circle class="pupila" cx="76" cy="55" r="6.5"/>
        <circle class="brillo" cx="46" cy="52" r="2"/><circle class="brillo" cx="78" cy="52" r="2"/>
      </g>
      <path class="pico" d="M55 66 L65 66 L60 75 Z"/>
      <path class="ala izquierda" d="M22 100 C10 80 14 66 28 62 C36 74 36 90 34 100 Z"/>
      <path class="ala derecha" d="M98 100 C110 80 106 66 92 62 C84 74 84 90 86 100 Z"/>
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
            <svg viewBox="0 0 24 24"><path d="M12 12a4 4 0 100-8 4 4 0 000 8zM4 20c0-4 4-6 8-6s8 2 8 6"/></svg>
          </span>
          <input id="username" name="username" type="text" value="${(login.username!'')}" placeholder="Usuario o correo"
                 autocomplete="username" autofocus aria-label="Usuario o correo"
                 <#if messagesPerField.existsError('username','password')>aria-invalid="true"</#if>>
        </label>
      </#if>

      <label class="lu-campo">
        <span class="lu-icono" aria-hidden="true">
          <svg viewBox="0 0 24 24"><path d="M6 11h12v9H6zM8 11V8a4 4 0 018 0v3"/></svg>
        </span>
        <input id="password" name="password" type="password" placeholder="Contraseña" autocomplete="current-password"
               aria-label="Contraseña" <#if usernameHidden??>autofocus</#if>
               <#if messagesPerField.existsError('username','password')>aria-invalid="true"</#if>>
        <button type="button" class="lu-ver" id="ver-clave" aria-label="Mostrar contraseña">
          <svg viewBox="0 0 24 24"><path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/></svg>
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
      <button class="lu-boton" name="login" id="kc-login" type="submit">Ingresar</button>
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
