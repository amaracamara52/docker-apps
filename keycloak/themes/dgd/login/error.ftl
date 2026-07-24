<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        <h2 id="kc-page-title" class="dgd-page-title">${msg("errorTitle")}</h2>
    <#elseif section = "form">
        <div id="kc-error-message" class="dgd-error-box">
            <div class="dgd-error-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="10"/>
                    <path d="M12 8v4M12 16h.01"/>
                </svg>
            </div>
            <p class="instruction">
                <#if message?has_content>
                    ${kcSanitize(message.summary)?no_esc}
                <#else>
                    Une erreur s'est produite.
                </#if>
            </p>
            <#if client?? && client.baseUrl?has_content>
                <p><a id="backToApplication" href="${client.baseUrl}" class="dgd-back-link">${msg("backToApplication")}</a></p>
            <#else>
                <p><a href="${url.loginUrl}" class="dgd-back-link">${msg("backToLogin")}</a></p>
            </#if>
        </div>
    </#if>
</@layout.registrationLayout>
