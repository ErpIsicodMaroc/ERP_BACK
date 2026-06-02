<#macro registrationLayout bodyClass="" displayInfo=false displayMessage=true displayRequiredFields=false>
    <!DOCTYPE html>
    <html lang="${locale.currentLanguageTag!'fr'}">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${msg("loginTitle", realm.displayName)!'Connexion'}</title>
        <link rel="icon" href="${url.resourcesPath}/img/Logo.png">
        <#if properties.styles?has_content>
            <#list properties.styles?split(' ') as style>
                <link href="${url.resourcesPath}/${style}" rel="stylesheet"/>
            </#list>
        </#if>
    </head>
    <body class="${bodyClass}">

    <div class="login-wrapper <#if bodyClass == 'reset' || bodyClass == 'update'>panel-right-side</#if>"
         id="login-wrapper">

        <!-- ===== PANNEAU GAUCHE : Branding (BLEU) ===== -->
        <div class="panel-left">
            <div class="panel-left-inner" id="parallax-content">
                <img src="${url.resourcesPath}/img/Logo.png" alt="Logo ISICOD" class="logo"
                     onerror="this.style.display='none'"/>
                <h2 class="brand-title">ERP Platform</h2>
                <p class="brand-desc">
                    Optimisez votre gestion d'entreprise.<br>
                    Une solution complète et intégrée pour piloter<br>
                    votre activité en toute simplicité.
                </p>
            </div>
        </div>

        <!-- ===== PANNEAU DROIT : Formulaire ===== -->
        <div class="panel-right">

            <#-- Sélecteur de langue -->
            <#if realm.internationalizationEnabled && locales??>
                <div class="lang-switcher">
                    <#list locales.supported as loc>
                        <a href="${loc.url}"
                           class="lang-btn <#if loc.active>active</#if>">
                            ${loc.languageTag?upper_case}
                        </a>
                    </#list>
                </div>
            </#if>

            <#nested "form">

        </div>

    </div>

    <script>
        /* ===== PARALLAX EFFECT (fidèle au design original) ===== */
        (function() {
            var content = document.getElementById('parallax-content');
            if (!content) return;
            document.addEventListener('mousemove', function(e) {
                if (window.innerWidth <= 768) return;
                var x = (window.innerWidth  / 2 - e.pageX) / 40;
                var y = (window.innerHeight / 2 - e.pageY) / 40;
                content.style.transform = 'translate(' + x + 'px, ' + y + 'px)';
            });
        })();
    </script>

    </body>
    </html>
</#macro>
