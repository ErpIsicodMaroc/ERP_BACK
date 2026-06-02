<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        ${kcSanitize(msg("errorTitle"))?no_esc}
    <#elseif section = "form">
        <div id="kc-error-message">
            <#if message.summary?contains("expir")>
                <!-- Title -->
                <h1 class="form-title" style="margin-bottom: 14px;">
                    <#if locale?? && locale.current == "en">
                        Expired link
                    <#else>
                        Lien expiré
                    </#if>
                </h1>

                <!-- Divider -->
                <div style="width: 60px; height: 3px; border-radius: 2px; background: linear-gradient(90deg, transparent, #1e88e5, transparent); margin: 0 auto 20px; filter: blur(0.6px);"></div>

                <!-- Message -->
                <p class="form-subtitle" style="margin-bottom: 24px;">
                    <#if locale?? && locale.current == "en">
                        This link is no longer valid. It may have already been used or its validity period has expired.
                    <#else>
                        Ce lien n'est plus valide. Il a peut-être déjà été utilisé ou sa durée de validité a expiré.
                    </#if>
                </p>
            <#else>
                <p class="instruction">${kcSanitize(message.summary)?no_esc}</p>
            </#if>
            <#if skipLink??>
            <#else>
                <#if client?? && client.baseUrl?has_content>
                    <p><a id="backToApplication" href="${client.baseUrl}">${kcSanitize(msg("backToApplication"))?no_esc}</a></p>
                </#if>
            </#if>
            <!-- Activation section" -->
                            <div id="activation-section" style="border: 1.5px solid #e2e8f2; padding: 24px; border-radius: 10px; text-align: left; box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);">
                            <p style="font-size: 13px; color: #5a6a85; line-height: 1.7; margin-bottom: 20px;">
                                <#if locale?? && locale.current == "en">
                                    You can request a new link by entering your email address below. Your admin will be notified and send you a new activation link.
                                <#else>
                                    Vous pouvez demander un nouveau lien en saisissant votre adresse e-mail ci-dessous. Votre administrateur sera notifié et vous enverra un nouveau lien d'activation.
                                </#if>
                            </p>

                            <style>
                              #email::placeholder {
                                color: #aaa;
                                opacity: 1;
                                font-weight: 400;
                                position: relative;
                                top: -2px
                              }
                            </style>

                            <div class="input-group">
                                <span class="input-icon">
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                                        <polyline points="22,6 12,13 2,6"/>
                                    </svg>
                                </span>
                                <input
                                    type="email"
                                    id="email"
                                    placeholder="votre@email.com"
                                    style="width: 100%; "/>
                            </div>

                            <button
                                onclick="requestNewLink()"
                                class="btn-login"
                                style="margin-top: 10px;">
                                <#if locale?? && locale.current == "en">
                                    Request a new link
                                <#else>
                                    Demander un nouveau lien
                                </#if>
                            </button>

                            <!-- Feedback message -->
                            <div id="feedback" style="display:none; margin-top: 14px; padding: 10px 14px; border-radius: 8px; font-size: 13px;"></div>

                        </div>
        </div>
    </#if>
      <script>
                const key = new URLSearchParams(window.location.search).get('key');
                let tokenType = 'unknown';
                if (key) {
                    try {
                        const payload = JSON.parse(atob(key.split('.')[1]));
                        tokenType = payload.typ;
                    } catch(e) {
                        tokenType = 'unknown';
                    }
                }
                if (tokenType === 'execute-actions') {
                    document.getElementById('activation-section').style.display = 'block';
                } else {
                    document.getElementById('activation-section').style.display = 'none';
                }
                </script>
            <script>
                function requestNewLink() {
                    const email = document.getElementById('email').value;
                    const feedback = document.getElementById('feedback');

                    if (!email) {
                        feedback.style.display = 'block';
                        feedback.style.background = '#fdecea';
                        feedback.style.color = '#c0392b';
                        feedback.style.border = '1px solid #f5c6c6';
                        feedback.textContent = 'Veuillez saisir votre adresse e-mail.';
                        return;
                    }

                    fetch('http://localhost:8080/api/auth/admin-global/users/request-reactivation', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: email
                    })
                    .then(res => {
                        feedback.style.display = 'block';
                        if (res.ok) {
                            feedback.style.background = '#e8f5e9';
                            feedback.style.color = '#276221';
                            feedback.style.border = '1px solid #a5d6a7';
                            feedback.textContent = 'Votre administrateur a été notifié. Vous recevrez un nouveau lien prochainement.';
                        } else {
                            feedback.style.background = '#fdecea';
                            feedback.style.color = '#c0392b';
                            feedback.style.border = '1px solid #f5c6c6';
                            feedback.textContent = 'Aucun compte trouvé avec cet e-mail.';
                        }
                    })
                    .catch(() => {
                        feedback.style.display = 'block';
                        feedback.style.background = '#fdecea';
                        feedback.style.color = '#c0392b';
                        feedback.style.border = '1px solid #f5c6c6';
                        feedback.textContent = 'Une erreur est survenue. Veuillez réessayer.';
                    });
                }
            </script>

</@layout.registrationLayout>