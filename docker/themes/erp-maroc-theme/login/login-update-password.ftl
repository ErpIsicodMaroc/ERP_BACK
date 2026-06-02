<#import "template.ftl" as layout>

<@layout.registrationLayout displayMessage=true bodyClass="update"; section>

    <#if section = "form">
        <div class="form-container">

            <#assign msg = message.summary!''>

            <#if message?has_content && (message.summary?contains("activer") || message.summary?contains("activate"))>
                 <h1 class="form-title">
                    <#if locale?? && locale.current == "en">
                        Set your password
                    <#else>
                        Définir votre mot de passe
                    </#if>
                 </h1>
                 <p class="form-subtitle">
                    <#if locale?? && locale.current == "en">
                        Welcome! Please set your password to activate your account.
                    <#else>
                        Veuillez définir votre mot de passe pour activer votre compte.
                    </#if>
                 </p>

            <#else>
                <h1 class="form-title">
                     <#if locale?? && locale.current == "en">New password<#else>Nouveau mot de passe</#if>
                </h1>
                    <p class="form-subtitle">
                        <#if locale?? && locale.current == "en">
                            Your new password must differ from previously used passwords.
                        <#else>
                            Votre nouveau mot de passe doit être différent des mots de passe précédemment utilisés.
                        </#if>
                    </p>
            </#if>

            <#if message?has_content && !(message.summary?contains("activer") || message.summary?contains("activate"))>
                <div class="alert alert-${message.type}">${kcSanitize(message.summary)?no_esc}</div>
            </#if>

            <form id="kc-update-form" action="${url.loginAction}" method="post">

                <#if username?has_content>
                    <input type="hidden" name="username" value="${username}"/>
                </#if>

                <!-- Nouveau mot de passe -->
                <div class="input-group">
                    <input
                            type="password"
                            id="password-new"
                            name="password-new"
                            placeholder=" "
                            autofocus
                    />

                    <label class="input-label">
                         <#if message?has_content && (message.summary?lower_case?contains("activer") || message.summary?lower_case?contains("activate"))>
                            <#if locale?? && locale.current == "en">Password<#else>Mot de passe</#if>
                         <#else>
                            <#if locale?? && locale.current == "en">New password<#else>Nouveau mot de passe</#if>
                         </#if>
                    </label>
                    <svg class="input-icon" viewBox="0 0 24 24">
                        <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"/>
                    </svg>
                    <svg class="input-icon-right toggle-password" data-target="password-new" viewBox="0 0 24 24">
                        <path class="eye-off" d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
                        <path class="eye-on" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" style="display:none"/>
                    </svg>
                </div>

                <!-- Barre de force du mot de passe -->
                <div class="progress-bar">
                    <div class="progress-fill" id="strength-bar"></div>
                </div>

                <!-- Critères de sécurité -->
                <div class="password-requirements">
                    <div class="req-item" id="req-length">
                        <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
                        <#if locale?? && locale.current == "en">At least 8 characters<#else>Au moins 8 caractères</#if>
                    </div>
                    <div class="req-item" id="req-upper">
                        <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
                        <#if locale?? && locale.current == "en">One uppercase letter<#else>Une lettre majuscule</#if>
                    </div>
                    <div class="req-item" id="req-number">
                        <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
                        <#if locale?? && locale.current == "en">A number &amp; a special character<#else>Un chiffre &amp; un caractère spécial</#if>
                    </div>
                </div>

                <!-- Confirmer mot de passe -->
                <div class="input-group">
                    <input
                            type="password"
                            id="password-confirm"
                            name="password-confirm"
                            placeholder=" "
                    />
                    <label class="input-label">
                        <#if locale?? && locale.current == "en">Confirm password<#else>Confirmer le mot de passe</#if>
                    </label>
                    <svg class="input-icon" viewBox="0 0 24 24">
                        <path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z"/>
                    </svg>
                    <svg class="input-icon-right toggle-password" data-target="password-confirm" viewBox="0 0 24 24">
                        <path class="eye-off" d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
                        <path class="eye-on" d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" style="display:none"/>
                    </svg>
                    <div class="error-msg" id="match-error">
                        <#if locale?? && locale.current == "en">Passwords do not match.<#else>Les mots de passe ne correspondent pas.</#if>
                    </div>
                </div>

                <#if message?has_content && (message.summary?contains("activer") || message.summary?contains("activate"))>
                    <button type="submit" class="btn-login" id="btn-confirm" disabled>
                        <div class="spinner"></div>
                        <span class="btn-text">
                            <#if locale?? && locale.current == "en">CONFIRM<#else>CONFIRMER</#if>
                        </span>
                    </button>
                <#else>
                    <button type="submit" class="btn-login" id="btn-save" disabled>
                        <div class="spinner"></div>
                        <span class="btn-text">
                            <#if locale?? && locale.current == "en">RESET PASSWORD<#else>RÉINITIALISER</#if>
                        </span>
                    </button>
                </#if>
            </form>
        </div>

        <script>
            (function() {
                var newPwd      = document.getElementById('password-new');
                var confirmPwd  = document.getElementById('password-confirm');
                var btnSave     = document.getElementById('btn-save');
                var btnConfirm  = document.getElementById('btn-confirm');
                var matchError  = document.getElementById('match-error');
                var strengthBar = document.getElementById('strength-bar');
                var reqLength   = document.getElementById('req-length');
                var reqUpper    = document.getElementById('req-upper');
                var reqNumber   = document.getElementById('req-number');
                var form        = document.getElementById('kc-update-form');
                var isStrong    = false;

                /* Toggle password visibility (les deux champs) */
                document.querySelectorAll('.toggle-password').forEach(function(btn) {
                    btn.addEventListener('click', function() {
                        var targetId = this.getAttribute('data-target');
                        var input    = document.getElementById(targetId);
                        var type     = input.getAttribute('type') === 'password' ? 'text' : 'password';
                        input.setAttribute('type', type);
                        var eyeOff = this.querySelector('.eye-off');
                        var eyeOn  = this.querySelector('.eye-on');
                        if (type === 'text') {
                            eyeOff.style.display = 'none';
                            eyeOn.style.display  = 'block';
                            this.style.fill = '#1178ff';
                        } else {
                            eyeOff.style.display = 'block';
                            eyeOn.style.display  = 'none';
                            this.style.fill = '#9ca3af';
                        }
                    });
                });

                /* Password strength meter */
                newPwd.addEventListener('input', function() {
                    var val   = this.value;
                    var score = 0;

                    if (val.length >= 8) { reqLength.classList.add('valid'); score++; }
                    else                 { reqLength.classList.remove('valid'); }

                    if (/[A-Z]/.test(val)) { reqUpper.classList.add('valid'); score++; }
                    else                   { reqUpper.classList.remove('valid'); }

                    if (/[0-9]/.test(val) && /[^A-Za-z0-9]/.test(val)) { reqNumber.classList.add('valid'); score++; }
                    else                                                  { reqNumber.classList.remove('valid'); }

                    if (val.length === 0)  { strengthBar.style.width = '0%'; }
                    else if (score === 1)  { strengthBar.style.width = '33%'; strengthBar.style.background = '#ef4444'; }
                    else if (score === 2)  { strengthBar.style.width = '66%'; strengthBar.style.background = '#f59e0b'; }
                    else if (score === 3)  { strengthBar.style.width = '100%'; strengthBar.style.background = '#10b981'; }

                    isStrong = (score === 3);
                    checkMatch();
                    validateForm();
                });

                confirmPwd.addEventListener('input', function() {
                    checkMatch();
                    validateForm();
                });

                function checkMatch() {
                    if (confirmPwd.value.length > 0 && newPwd.value !== confirmPwd.value) {
                        confirmPwd.classList.add('invalid');
                        matchError.style.display = 'block';
                        return false;
                    } else {
                        confirmPwd.classList.remove('invalid');
                        matchError.style.display = 'none';
                        return true;
                    }
                }

                function validateForm() {
                    if (isStrong && newPwd.value === confirmPwd.value && confirmPwd.value !== '') {
                        if (btnSave) btnSave.removeAttribute('disabled');
                        if (btnConfirm) btnConfirm.removeAttribute('disabled');
                    } else {
                        if (btnSave) btnSave.setAttribute('disabled', 'true');
                        if (btnConfirm) btnConfirm.setAttribute('disabled', 'true');
                    }
                }

                /* Loading state on submit */
                if (form && btnSave) {
                                                    form.addEventListener('submit', function(e) {
                                                        if (!btnSave.hasAttribute('disabled')) {
                                                            e.preventDefault();
                                                            btnSave.classList.add('loading');
                                                            btnSave.disabled = true;

                                                            fetch(form.action, {
                                                                method: 'POST',
                                                                body: new FormData(form),
                                                                redirect: 'manual',
                                                                 credentials: 'same-origin'
                                                            })
                                                            .then(function() {
                                                                window.location.href = '${url.loginUrl}';
                                                            })
                                                            .catch(function() {
                                                                window.location.href = '${url.loginUrl}';
                                                            });
                                                        }
                                                    });
                                                }

                if (form && btnConfirm) {
                    form.addEventListener('submit', function(e) {
                        if (btnConfirm.hasAttribute('disabled')) {
                            e.preventDefault();
                        } else {
                            btnConfirm.classList.add('loading');
                            btnConfirm.disabled = true;
                        }
                    });
                }
            })();
        </script>
    </#if>

</@layout.registrationLayout>
