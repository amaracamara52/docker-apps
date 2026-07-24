<#import "template.ftl" as layout>
<@layout.registrationLayout displayMessage=false; section>
    <#if section = "header">
        <h2 id="kc-page-title" class="dgd-page-title">
            <#if messageHeader??>${messageHeader}<#else>${msg("requiredActionTitle")}</#if>
        </h2>
    <#elseif section = "form">
        <div id="kc-info-message" class="dgd-info-box">
            <p class="instruction">
                ${message.summary}
                <#if requiredActions??>
                    <#list requiredActions as reqActionItem>
                        <strong>${kcSanitize(msg("requiredAction.${reqActionItem}"))?no_esc}</strong><#sep>, </#list>
                    </#list>
                </#if>
            </p>
            <#if skipLink??>
            <#else>
                <#if pageRedirectUri?has_content>
                    <p><a href="${pageRedirectUri}" class="dgd-back-link">${kcSanitize(msg("backToApplication"))?no_esc}</a></p>
                <#elseif actionUri?has_content>
                    <p><a href="${actionUri}" class="dgd-back-link dgd-btn-primary-link">${kcSanitize(msg("proceedWithAction"))?no_esc}</a></p>
                <#elseif (client.baseUrl)?has_content>
                    <p><a href="${client.baseUrl}" class="dgd-back-link">${kcSanitize(msg("backToApplication"))?no_esc}</a></p>
                </#if>
            </#if>
        </div>
    </#if>
</@layout.registrationLayout>
