<#import "template.ftl" as layout>

<@layout.registrationLayout displayMessage=!messagesPerField.existsError('username') bodyClass="reset"; section>

    <#if section = "form">
        <div class="form-container">

            <h1 class="form-title">
                <#if locale?? && locale.current == "en">Forgot password?<#else>Mot de passe oublié ?</#if>
            </h1>
            <p class="form-subtitle">
                <#if locale?? && locale.current == "en">
                    Enter your email — we'll send you a secure reset link.
                <#else>
                    Entrez votre email, nous vous enverrons un lien de réinitialisation sécurisé.
                </#if>
            </p>

            <#-- Info box (fidèle au design original) -->
            <div class="info-box">
                <div class="info-box-title">
                    <svg viewBox="0 0 24 24">
                        <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/>
                    </svg>
                    <#if locale?? && locale.current == "en">Reset via email<#else>Réinitialisation par email</#if>
                </div>
                <p>
                    <#if locale?? && locale.current == "en">
                        A secure link will be sent to the provided address.
                    <#else>
                        Un lien sécurisé sera envoyé à l'adresse fournie.
                    </#if>
                </p>
            </div>

            <#if message?has_content>
                <div class="alert alert-${message.type}">${kcSanitize(message.summary)?no_esc}</div>
            </#if>

            <form id="kc-reset-form" action="${url.loginAction}" method="post">

                <div class="input-group">
                    <input
                            type="text"
                            id="username"
                            name="username"
                            placeholder=" "
                            value="${(auth.attemptedUsername!'')}"
                            autofocus
                            <#if messagesPerField.existsError('username')>class="invalid"</#if>
                    />
                    <label class="input-label">
                        <#if locale?? && locale.current == "en">Professional email<#else>utilisateur@exemple.com</#if>
                    </label>
                    <svg class="input-icon" viewBox="0 0 24 24">
                        <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                    </svg>
                </div>

                <button type="submit" class="btn-login" id="kc-reset-btn">
                    <div class="spinner"></div>
                    <span class="btn-text">
                        <#if locale?? && locale.current == "en">SEND RESET LINK<#else>ENVOYER LE LIEN</#if>
                    </span>
                </button>

                <div class="forgot-password">
                    <a href="${url.loginUrl}">
                        ← <#if locale?? && locale.current == "en">Back to login<#else>Retour à la connexion</#if>
                    </a>
                </div>

            </form>
        </div>

        <script>
            (function() {
                var btn  = document.getElementById('kc-reset-btn');
                var form = document.getElementById('kc-reset-form');
                if (btn && form) {
                    form.addEventListener('submit', function() {
                        btn.classList.add('loading');
                        btn.disabled = true;
                    });
                }
            })();
        </script>
    </#if>

</@layout.registrationLayout>
