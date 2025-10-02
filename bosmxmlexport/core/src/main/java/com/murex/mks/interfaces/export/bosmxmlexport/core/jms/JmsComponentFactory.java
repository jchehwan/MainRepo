package com.murex.mks.interfaces.export.bosmxmlexport.core.jms;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;

import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import org.apache.camel.Component;
import org.apache.camel.component.jms.JmsComponent;
import org.apache.camel.component.jms.JmsConfiguration;
import org.apache.camel.support.jndi.JndiContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.connection.UserCredentialsConnectionFactoryAdapter;
import org.springframework.jms.support.destination.JndiDestinationResolver;
//import com.sun.jndi.fscontext.RefFSContextFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.inject.Named;
import javax.jms.ConnectionFactory;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
//import murex.apps.middleware.client.core.server.connection.transaction.TransactionManager;
import java.util.Properties;

@ApplicationScoped
public class JmsComponentFactory {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers
    //~ ----------------------------------------------------------------------------------------------------------------

    public static final String BOSMXMLEXPORT_JMS = "bosmxmlexportJms";
    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------

    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;



    @Produces
    @Named(BOSMXMLEXPORT_JMS)
    public Component teJmsOutboundComponent() throws Exception {
        return produceJmsComponent();
    }

    private Component produceJmsComponent() throws Exception {
        try {
            Properties jndiEnvironment = getJndiProperties();
            ConnectionFactory connectionFactory = getConnectionFactory(jndiEnvironment);

            JndiDestinationResolver jndiDestinationResolver = new JndiDestinationResolver();
            jndiDestinationResolver.setJndiEnvironment(jndiEnvironment);

            UserCredentialsConnectionFactoryAdapter factoryAdapter = new UserCredentialsConnectionFactoryAdapter();
            factoryAdapter.setUsername(bosmxmlexportPropertiesLoader.getJmsUsername());
            factoryAdapter.setPassword(bosmxmlexportPropertiesLoader.getJmsPassword());
            factoryAdapter.setTargetConnectionFactory(connectionFactory);

            JmsConfiguration configuration = new JmsConfiguration(factoryAdapter);
            configuration.setDestinationResolver(jndiDestinationResolver);
            configuration.setTransacted(false);

            return JmsComponent.jmsComponent(configuration);
        } catch (Throwable e) {
            log.error("Error Creating JMS queue:",e);
            throw new Exception(e);
        }
    }

    private ConnectionFactory getConnectionFactory(Properties jndiEnvironment) throws NamingException {
        Context context = new InitialContext(jndiEnvironment);
        return (ConnectionFactory) context.lookup(bosmxmlexportPropertiesLoader.getJmsbosmxmlexportConnectionFactory());
    }

    private Properties getJndiProperties() {
        Properties jndiEnvironment = new Properties();
        jndiEnvironment.setProperty(JndiContext.INITIAL_CONTEXT_FACTORY, bosmxmlexportPropertiesLoader.getJndiContextFactory());
        jndiEnvironment.setProperty(JndiContext.PROVIDER_URL, bosmxmlexportPropertiesLoader.getJndiProviderUrl());

        return jndiEnvironment;
    }
}
