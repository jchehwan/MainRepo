package com.murex.mks.interfaces.export.bosmxmlexport.core;

import com.murex.connectivity.api.bo.statics.CounterpartyService;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.ObjectType;
import com.murex.mks.interfaces.export.bosmxmlexport.core.mock.MockLifecycleManagement;
import com.murex.mks.interfaces.export.bosmxmlexport.core.mock.OspServiceMock;
import murex.connectivity.test.extension.FileResources;

import murex.connectivity.test.extension.FileResourcesExtension;
import murex.connectivity.core.broker.MxBrokerMessage;
import murex.connectivity.core.broker.MxBrokerMessageBuilder;
import murex.connectivity.core.cdi.camel.CdiPropertiesComponent;
import murex.connectivity.core.cdi.configuration.ConfigPropertyBeanFactory;
import murex.connectivity.core.configuration.Config;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.builder.AdviceWithRouteBuilder;
import org.apache.camel.cdi.CdiCamelConfiguration;
import org.apache.camel.cdi.CdiCamelExtension;
import org.apache.camel.cdi.Uri;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.support.DefaultExchange;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.shrinkwrap.api.Archive;
import org.jboss.shrinkwrap.api.Filters;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.asset.EmptyAsset;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.Test;


import javax.enterprise.event.Observes;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.xml.bind.JAXBException;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;
import static murex.connectivity.test.util.FileUtil.readProperties;
import static org.apache.camel.component.mock.MockEndpoint.assertIsSatisfied;
import org.junit.jupiter.api.Order;


@ExtendWith(ArquillianExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BbgrhubInterfaceAssemblyTest {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers
    //~ ----------------------------------------------------------------------------------------------------------------

    @Config
    @Produces
    private static final Properties configuration = readProperties("bbgrhub.properties");

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------
    @Produces
    private CounterpartyService counterpartyService;

    @Inject
    private MockLifecycleManagement mockLifecycleManagement;


    @RegisterExtension
    public FileResourcesExtension files = new FileResourcesExtension(); //Inject a rule helper to read file from test resources

    @Inject
    private ModelCamelContext context; //Retrieve the camel context to be able to start it and add mocks.

    @Inject
    private BosmxmlexportInterfaceContext managedInterfaceContext;

    @Inject
    @Uri("direct:MxBrokerMock")
    private ProducerTemplate mxBrokerMock;

    @Inject
    @Uri("direct:ErrorOspResponseMock")
    private ProducerTemplate errorOspResponseMock;

    @Inject
    @Uri("mock:Message sent to OSP")
    private MockEndpoint errorOspMock;

    @Inject
    @Uri("mock:NakBbgOspUrl")
    private MockEndpoint nakOspMock;

    @Inject
    @Uri("mock:Message Sent To Jms Endpoint")
    private MockEndpoint oubtoundJmsMock;

    @Inject
    @Uri("mock:ContractPartiesAlternateIdsInjector")
    private MockEndpoint contractPartiesAlternateIdsInjectorMock;

    @Inject
    @Uri("mock:DeliverablePartiesAlternateIdsInjector")
    private MockEndpoint deliverablePartiesAlternateIdsInjectorMock;

    @Inject
    @Uri("mock:processBosObject")
    private MockEndpoint processBosObjectMock;

    @Inject
    @Uri("direct:MxBrokerMock")
    private ProducerTemplate mxBrokerMockBbg;

    @Inject
    @Uri("mock:ackBbgBean")
    private MockEndpoint ackBbgmock;

    @Inject
    @Uri("direct:BbgAckFromJmsMock")
    private ProducerTemplate ackFromBbgJmsMock;


    public BbgrhubInterfaceAssemblyTest() throws JAXBException {
    }

    private void configuration(@Observes CdiCamelConfiguration configuration) {
        configuration.autoStartContexts(false);
    }

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Deployment
    public static Archive<?> deployMurexComponent() {
        System.setProperty("javax.net.ssl.keyStorePassword", "storePassword");
        System.setProperty("javax.net.ssl.keyStore", "src/test/resources/keystores/connectivity_secretkey.jceks");
        System.setProperty("javax.net.ssl.keyStoreType", "JCEKS");
        //J-
        return ShrinkWrap.create(JavaArchive.class)
                // CDI configuration
                .addClass(ConfigPropertyBeanFactory.class)
                // Managaged interface context
                .addClass(BosmxmlexportInterfaceContext.class)
                .addClass(OspServiceMock.class)
                // Camel CDI
                .addPackage(CdiCamelExtension.class.getPackage())
                .addPackage(CdiPropertiesComponent.class.getPackage())
                // Exclude test classes
                .addPackages(true, Filters.exclude(".*Test.*"), BosmxmlexportManagedInterface.class.getPackage())
                // Bean archive deployment descriptor
                .addAsManifestResource(EmptyAsset.INSTANCE, "beans.xml");
        //J+
    }

    private void resetMocks(){
        errorOspMock.reset();
        oubtoundJmsMock.reset();
        processBosObjectMock.reset();
        contractPartiesAlternateIdsInjectorMock.reset();
        deliverablePartiesAlternateIdsInjectorMock.reset();
        ackBbgmock.reset();
    }


    @Test
    @Order(1)
    public void initializeRouteMocking() throws Exception {
        // customize the route
        AdviceWith.adviceWith(context.getRouteDefinition(MXBROKER_CONTRACT_LISTENER), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                replaceFromWith("direct:MxBrokerMock");
            }
        });
        AdviceWith.adviceWith(context.getRouteDefinition(MXBROKER_EVENT_LISTENER), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() {
                replaceFromWith("direct:MxBrokerEventMock");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("ProcessErrorOspResponse"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                replaceFromWith("direct:ErrorOspResponseMock");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("ProcessBbgAckMessageFromJms"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                replaceFromWith("direct:BbgAckFromJmsMock");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("SendToErrorOspRoute"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                weaveById("Message sent to OSP").replace().to("mock:Message sent to OSP");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("ProcessBosObject"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                interceptFrom("direct:processBosObject").to(processBosObjectMock);
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition(JMS_ROUTE_ID), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                weaveById("Message Sent To Jms Endpoint").replace().to("mock:Message Sent To Jms Endpoint");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("ProcessBosObject"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                weaveById("ContractPartiesAlternateIdsInjector").replace().to("mock:ContractPartiesAlternateIdsInjector");
            }
        });

        context.start();
    }


    @Test
    @Order(2)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testContractBosBbg() throws Exception {
        resetMocks();

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);

        Exchange exchange = new DefaultExchange(context);

        String testEventName = ObjectType.Contract.toString();
        String testEventId = "Event-1234";
        String testInputXml = files.read(0);

        MxBrokerMessage mxBrokerMessage = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader("EventName",testEventName)
                .addHeader("eventId",testEventId)
                .addBody("PAYLOAD",testInputXml)
                .build();
        exchange.getIn().setBody(mxBrokerMessage);

        mxBrokerMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);

        BosObject inputBosObject = new BosObject(exchange.getExchangeId(),testEventId,testEventName ,testInputXml);
        BosObject processedBosObject = (BosObject)(processBosObjectMock.getExchanges().get(0).getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT));
        Assertions.assertEquals(inputBosObject, processedBosObject);

    }

    @Test
    @Order(3)
    @FileResources(files = {"testFiles/jms/sample_ack.xml"},charset="UTF-8")
    public void testAckBbg() throws Exception {
        resetMocks();
        Exchange exchange = new DefaultExchange(context);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);
        ackBbgmock.expectedMessageCount(1);

        exchange.getIn().setHeader("JMSCorrelationID","test-corr-id");
        exchange.getIn().setBody(files.read(0));

        ackFromBbgJmsMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);

    }

    @Test
    @Order(3)
    @FileResources(files = {"testFiles/jms/sample_nak.xml"},charset="UTF-8")
    public void testNakBbg() throws Exception {
        resetMocks();
        //Create exchange to be sent to interface
        Exchange exchange = new DefaultExchange(context);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);


        exchange.getIn().setHeader("JMSCorrelationID","test-corr-id");
        exchange.getIn().setBody(files.read(0));

        ackFromBbgJmsMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

}