package schedule_parc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    private String serverUrl = "http://localhost:8284";
    private String realm = "douanes";
    private String clientId = "syrev-backend";
    private String codeDeclarantClaim = "code_declarant";

    public String getIssuerUri() {
        return serverUrl + "/realms/" + realm;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getRealm() {
        return realm;
    }

    public void setRealm(String realm) {
        this.realm = realm;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getCodeDeclarantClaim() {
        return codeDeclarantClaim;
    }

    public void setCodeDeclarantClaim(String codeDeclarantClaim) {
        this.codeDeclarantClaim = codeDeclarantClaim;
    }
}
