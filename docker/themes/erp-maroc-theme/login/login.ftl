<#import "template.ftl" as layout>

<@layout.registrationLayout displayMessage=!messagesPerField.existsError('username','password'); section>

    <#if section = "form">
        <div class="form-container">

            <h1 class="form-title">
                <#if locale?? && locale.current == "en">Sign In<#else>Connexion</#if>
            </h1>
            <p class="form-subtitle">
                <#if locale?? && locale.current == "en">
                    Enter your credentials to access your workspace.
                <#else>
                    Veuillez entrer vos identifiants pour accéder à votre espace.
                </#if>
            </p>

            <#-- Message d'erreur global -->
            <#if message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
                <div class="alert alert-${message.type}">${kcSanitize(message.summary)?no_esc}</div>
            </#if>

            <form id="kc-form-login" action="${url.loginAction}" method="post">

                <!-- Champ Utilisateur -->
                <div class="input-group">
                    <input
                            type="text"
                            id="username"
                            name="username"
                            placeholder=" "
                            value="${(login.username!'')}"
                            autocomplete="off"
                            autofocus
                            <#if messagesPerField.existsError('username','password')>class="invalid"</#if>
                    />
                    <label class="input-label">
                        <#if locale?? && locale.current == "en">Username or email<#else>Nom d'utilisateur</#if>
                    </label>
                    <svg class="input-icon" viewBox="0 0 24 24">
                        <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                    </svg>
                </div>

                <!-- Champ Mot de passe -->
                <div class="input-group">
                    <input
                            type="password"
                            id="password"
                            name="password"
                            placeholder=" "
                            autocomplete="current-password"
                            <#if messagesPerField.existsError('username','password')>class="invalid"</#if>
                    />
                    <label class="input-label">
                        <#if locale?? && locale.current == "en">Password<#else>Mot de passe</#if>
                    </label>
                    <svg class="input-icon" viewBox="0 0 24 24">
                        <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"/>
                    </svg>
                    <!-- Toggle visibilité -->
                    <svg class="input-icon-right" id="toggle-password" viewBox="0 0 24 24" title="Afficher/Masquer">
                        <path id="eye-off-path" d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
                        <path id="eye-on-path" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" style="display:none"/>
                    </svg>
                </div>

                <#-- Remember me -->
                <#if realm.rememberMe && !usernameEditDisabled??>
                    <div class="remember-me">
                        <label>
                            <input
                                    type="checkbox"
                                    id="rememberMe"
                                    name="rememberMe"
                                    <#if login.rememberMe??>checked</#if>
                            />
                            <#if locale?? && locale.current == "en">Remember me<#else>Se souvenir de moi</#if>
                        </label>
                    </div>
                </#if>

                <button type="submit" class="btn-login" id="kc-login">
                    <div class="spinner"></div>
                    <span class="btn-text">
                        <#if locale?? && locale.current == "en">SIGN IN<#else>SE CONNECTER</#if>
                    </span>
                </button>

                <#if realm.resetPasswordAllowed>
                    <div class="forgot-password">
                        <a href="${url.loginResetCredentialsUrl}">
                            <#if locale?? && locale.current == "en">Forgot password?<#else>Mot de passe oublié ?</#if>
                        </a>
                    </div>
                </#if>

            </form>
        </div>

        <script>
            (function() {
                /* Loading state on submit */
                var btn  = document.getElementById('kc-login');
                var form = document.getElementById('kc-form-login');
                if (btn && form) {
                    form.addEventListener('submit', function() {
                        btn.classList.add('loading');
                        btn.disabled = true;
                    });
                }

                /* Toggle password visibility */
                var toggleBtn = document.getElementById('toggle-password');
                var pwdInput  = document.getElementById('password');
                var eyeOff    = document.getElementById('eye-off-path');
                var eyeOn     = document.getElementById('eye-on-path');

                if (toggleBtn && pwdInput) {
                    toggleBtn.addEventListener('click', function() {
                        var type = pwdInput.getAttribute('type') === 'password' ? 'text' : 'password';
                        pwdInput.setAttribute('type', type);
                        if (type === 'text') {
                            eyeOff.style.display = 'none';
                            eyeOn.style.display  = 'block';
                            toggleBtn.style.fill = '#1178ff';
                        } else {
                            eyeOff.style.display = 'block';
                            eyeOn.style.display  = 'none';
                            toggleBtn.style.fill = '#9ca3af';
                        }
                    });
                }
            })();
        </script>
    </#if>

</@layout.registrationLayout>
