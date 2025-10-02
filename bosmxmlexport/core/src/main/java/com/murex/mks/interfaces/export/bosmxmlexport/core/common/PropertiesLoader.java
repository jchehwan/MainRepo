package com.murex.mks.interfaces.export.bosmxmlexport.core.common;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.ObjectType;
import murex.connectivity.core.cdi.literal.EncryptedLiteral;
import murex.connectivity.core.configuration.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;

@ApplicationScoped
public class PropertiesLoader {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers
    //~ ----------------------------------------------------------------------------------------------------------------

    public static final String BLANK_PASSWORD_WARN_MESSAGE = "The password for the user {} and queue name {} is empty and the interface tries to set the JMS endpoint anyway.";
    private static final String BLANK_PROPERTY_ERROR_MESSAGE = "Please make sure you have completed: ";
    private static final String INVALID_OBJECT_ERROR_MESSAGE = "Unsupported Object type: ";
    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------

    @Inject
    @ConfigProperty(name = "bosmxmlexport.ourparty")
    private String ourparty;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.jndi.connectionFactoryName")
    private String jmsbosmxmlexportConnectionFactory;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.java.naming.factory.initial")
    private String jndiContextFactory;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.java.naming.provider.url")
    private String jndiProviderUrl;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.encryption.entry.key")
    private String ENCRYPTION_ENTRY_KEY;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.encryption.logon.cypher")
    private String ENCRYPTION_LOGON_CYPHER;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.jms.outbound.queue.name")
    private String jmsbosmxmlexportOutboundQueue;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.jms.inbound.queue.name")
    private String jmsbosmxmlexportInboundQueue;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.network.connection")
    private String jmsConnectionType;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.jms.username")
    private String jmsUsername;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.jms.password")
    private Instance<String> jmsPassword;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.messageSelector")
    private String messageSelector;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.objectType")
    private String objectType;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.objectIdPath")
    private String objectIdPath;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.objectVersionPath")
    private String objectVersionPath;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.mxmlexchange.repositoryQueueName")
    private String repositoryQueueName;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.mxmlexchange.authorizationQueueName")
    private String authorizationQueueName;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.enableEvents", defaultValue = "false")
    private boolean enableEvents;

    @Inject
    @ConfigProperty(name = "bosmxmlexport.enableEnrichment", defaultValue = "true")
    private boolean enableEnrichment;


    @Inject
    @ConfigProperty(name = "bosmxmlexport.enrichment.exclude.products", defaultValue = "")
    private String productsExcludedFromEnrichment;

    @Inject
    @ConfigProperty(name ="bosmxmlexport.enableAckBbg",defaultValue = "false")
    private boolean enableAckBbg;

    @Inject
    @ConfigProperty(name="bosmxmlexport.maxErrorCount")
    private int maxErrorCount;


    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------


    public int getMaxErrorCount() {
        return maxErrorCount;
    }

    public String getOurparty() { return ourparty; }

    public String getJmsbosmxmlexportConnectionFactory() {
        return jmsbosmxmlexportConnectionFactory;
    }

    public String getJndiContextFactory() {
        return jndiContextFactory;
    }

    public String getJndiProviderUrl() {
        return jndiProviderUrl;
    }

    public String getJmsOutboundQueue() {
        return jmsbosmxmlexportOutboundQueue;
    }

    public String getJmsInboundQueue() {
        return jmsbosmxmlexportInboundQueue;
    }

    public String getJmsUsername() {
        return jmsUsername;
    }

    public String getJmsConnectionType() {
        return jmsConnectionType;
    }

    public String getMessageSelector() {
        return messageSelector;
    }

    public String getObjectType() {
        return objectType;
    }

    public String getObjectIdPath() {
        return objectIdPath;
    }

    public String getObjectVersionPath() {
        return objectVersionPath;
    }

    public String getRepositoryQueueName() {
        return repositoryQueueName;
    }

    public String getAuthorizationQueueName() {
        return authorizationQueueName;
    }

    public boolean isEnableEnrichment() {
        return enableEnrichment;
    }

    public String getProductsExcludedFromEnrichment() {
        return productsExcludedFromEnrichment;
    }

    public boolean isEnableAckBbg(){return enableAckBbg;}

    public String getJmsPassword() throws Exception {
        String password = jmsPassword.get();
        if (password == null || password.equals("")) {
            log.warn(BLANK_PASSWORD_WARN_MESSAGE, jmsUsername, jmsbosmxmlexportOutboundQueue);
            return password;
        } else {
            EncryptedLiteral aa = new EncryptedLiteral(ENCRYPTION_ENTRY_KEY, ENCRYPTION_LOGON_CYPHER);
            return jmsPassword.select(new EncryptedLiteral(ENCRYPTION_ENTRY_KEY, ENCRYPTION_LOGON_CYPHER)).get();
        }
    }

    public void validate() {

        StringBuilder errorMessages = new StringBuilder();
        errorMessages.append(obtainValidationMessage(jmsbosmxmlexportConnectionFactory, "bosmxmlexport.jndi.connectionFactoryName\n"));
        errorMessages.append(obtainValidationMessage(jndiContextFactory, "bosmxmlexport.java.naming.factory.initial\n"));
        errorMessages.append(obtainValidationMessage(jndiProviderUrl, "bosmxmlexport.java.naming.provider.url\n"));
        errorMessages.append(obtainValidationMessage(jmsbosmxmlexportOutboundQueue, "bosmxmlexport.jms.outbound.queue.name\n"));
        errorMessages.append(obtainValidationMessage(jmsbosmxmlexportInboundQueue, "bosmxmlexport.jms.inbound.queue.name\n"));
        errorMessages.append(obtainValidationMessage(jmsUsername, "bosmxmlexport.jms.username\n"));
        errorMessages.append(obtainObjectTypeValidationMessage(objectType, "bosmxmlexport.objectType\n"));

        //TODO: Throw Error validating properties file
        /*if (errorMessages.length() > 0) {
            throw new ConnectivityException(errorMessages.toString().trim());
        }*/
    }

    private StringBuilder obtainValidationMessage(String propertyValue, String propertyName) {
        StringBuilder errorMessages = new StringBuilder();
        if (propertyValue == null || propertyValue.equals("")) {
            errorMessages.append(BLANK_PROPERTY_ERROR_MESSAGE).append(propertyName);
        }
        return errorMessages;
    }

    private StringBuilder obtainObjectTypeValidationMessage(String propertyValue, String propertyName) {
        StringBuilder errorMessages = new StringBuilder();
        if (propertyValue == null || propertyValue.equals("")) {
            errorMessages.append(BLANK_PROPERTY_ERROR_MESSAGE).append(propertyName);
        }
        else{
            try{ ObjectType.valueOf(objectType);}
            catch (Exception e) { errorMessages.append(INVALID_OBJECT_ERROR_MESSAGE).append(propertyValue); }
        }
        return errorMessages;
    }

    public void setOurparty(String ourparty) {
        this.ourparty = ourparty;
    }

    public boolean isEnableEvents() {
        return enableEvents;
    }
}
