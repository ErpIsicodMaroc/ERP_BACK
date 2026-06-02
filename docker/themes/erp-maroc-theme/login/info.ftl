<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        <#if messageHeader??>
            ${kcSanitize(msg("${messageHeader}"))?no_esc}
        <#else>
            ${message.summary}
        </#if>
    <#elseif section = "form">

        <#assign isActivation = false>
        <#if requiredActions??>
            <#list requiredActions as action>
                <#if action == "VERIFY_EMAIL" || action == "UPDATE_PASSWORD">
                    <#assign isActivation = true>
                </#if>
            </#list>
        </#if>

         <#if isActivation>
            <div class="form-container" style="text-align: center;">
                <div style="display: flex; justify-content: center; margin-bottom: 20px;">
                    <div style="width: 64px; height: 64px; border-radius: 50%; background: linear-gradient(145deg, #42a5f5 0%, #1e88e5 50%, #1565c0 100%); display: flex; align-items: center; justify-content: center; box-shadow: 0 8px 24px rgba(30, 136, 229, 0.35), 0 4px 12px rgba(30, 136, 229, 0.2);">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="#ffffff" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                        </svg>
                    </div>
                </div>


                <h1 class="form-title" style="margin-bottom: 14px;">Bienvenue !</h1>


                <div style="width: 60px; height: 3px; border-radius: 2px; background: linear-gradient(90deg, transparent, #1e88e5, transparent); margin: 0 auto 20px; filter: blur(0.6px);"></div>


                <p class="form-subtitle" style="margin-bottom: 20px;">
                    Votre compte est prêt. Cliquez sur le bouton ci-dessous pour définir votre mot de passe.
                </p>


                <div style="background: #f0f6ff; border: 1.5px solid #d0e4f7; border-radius: 12px; padding: 12px 16px; margin-bottom: 28px; display: flex; align-items: flex-start; gap: 10px; text-align: left;">
                    <svg style="flex-shrink: 0; margin-top: 2px;" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#1e88e5" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10"/>
                        <line x1="12" y1="8" x2="12" y2="12"/>
                        <line x1="12" y1="16" x2="12.01" y2="16"/>
                    </svg>
                    <span style="font-size: 13px; color: #2c3e5d; line-height: 1.6;">
                        Ce lien est à usage unique et expirera après utilisation.
                    </span>
                </div>


                <#if actionUri?has_content>
                    <a href="${actionUri}" class="btn-login" style="display: block; text-align: center; text-decoration: none;">
                        Continuer
                    </a>
                </#if>
            </div>

        <#else>

            <div class="form-container" style="text-align: center;">

                <h1 class="form-title" style="margin-bottom: 14px;">Votre compte est activé !</h1>


                <div style="width: 60px; height: 3px; border-radius: 2px; background: linear-gradient(90deg, transparent, #1e88e5, transparent); margin: 0 auto 20px; filter: blur(0.6px);"></div>


                <#if message?has_content && message.summary == msg("accountUpdatedMessage")>
                    <p class="form-subtitle" style="margin-bottom: 30px; margin-top: 20px;">
                        Mot de passe défini avec succès. Vous pouvez maintenant vous connecter.
                    </p>
                <#else>
                    <p class="form-subtitle" style="margin-bottom: 28px;">
                        ${message.summary}<#if requiredActions??><#list requiredActions>: <b><#items as reqActionItem>${kcSanitize(msg("requiredAction.${reqActionItem}"))?no_esc}<#sep>, </#items></b></#list><#else></#if>
                    </p>
                </#if>
                <#if skipLink??>
                <#else>
                    <#if pageRedirectUri?has_content>
                        <!-- a href="${url.loginUrl}" class="btn-login" style="display: block; text-align: center; text-decoration: none;">
                            ${kcSanitize(msg("backToApplication"))?no_esc}
                        </a -->
                        <a href="http://localhost:4200" class="btn-login" style="display: block; text-align: center; text-decoration: none;">
                                    Se connecter
                        </a>

                    <#elseif actionUri?has_content>
                        <a href="${actionUri}" class="btn-login" style="display: block; text-align: center; text-decoration: none;">
                            ${kcSanitize(msg("proceedWithAction"))?no_esc}
                        </a>
                    <#elseif (client.baseUrl)?has_content>
                        <a href="${url.loginUrl}" class="btn-login" style="display: block; text-align: center; text-decoration: none;">
                            ${kcSanitize(msg("backToApplication"))?no_esc}
                        </a>
                    </#if>
                </#if>

            </div>

        </#if>
    </#if>
</@layout.registrationLayout>