/**
 *  Copyright Murex S.A.S., 2003-2017. All Rights Reserved.
 *
 *  This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 *  express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */
package com.murex.mks.interfaces.export.bosmxmlexport.core;

import com.murex.connectivity.api.bo.statics.CounterpartyService;
import com.murex.connectivity.api.osp.*;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosKeys;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.ObjectType;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.OspAction;
import com.murex.mks.interfaces.export.bosmxmlexport.core.mock.MockLifecycleManagement;
import com.murex.mks.interfaces.export.bosmxmlexport.core.mock.OspServiceMock;
import com.murex.mks.interfaces.export.bosmxmlexport.core.osp.PayLoadType;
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
public class BosmxmlexportInterfaceAssemblyTest {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers
    //~ ----------------------------------------------------------------------------------------------------------------

    @Config
    @Produces
    private static final Properties configuration = readProperties("bosmxmlexport.properties");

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

    @Inject
    @Uri("mock:NakBbgOspUrl")
    private MockEndpoint nakOspMock;


    public BosmxmlexportInterfaceAssemblyTest() throws JAXBException {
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
        AdviceWith.adviceWith(context.getRouteDefinition(JMS_ROUTE_ID), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                weaveById("Message Sent To Jms Endpoint").replace().to("mock:Message Sent To Jms Endpoint");
            }
        });

        AdviceWith.adviceWith(context.getRouteDefinition("ProcessBosObject"), context, new AdviceWithRouteBuilder() {
            @Override
            public void configure() throws Exception {
                interceptFrom("direct:processBosObject").to(processBosObjectMock);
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
    public void testContractBos() throws Exception {
        resetMocks();

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);
        contractPartiesAlternateIdsInjectorMock.expectedMessageCount(1);
        deliverablePartiesAlternateIdsInjectorMock.expectedMessageCount(0);

        Exchange exchange = new DefaultExchange(context);

        String testEventName = ObjectType.Contract.toString();
        String testEventId = "Event-1234";
        String testInputXml = files.read(0);
        String familyGroupType = "IRD|REPO|REPO";

        MxBrokerMessage mxBrokerMessage = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader(BosKeys.eventName.name(), testEventName)
                .addHeader(BosKeys.eventId.name(), testEventId)
                .addHeader(BosKeys.FamilyGroupType.name(), familyGroupType)
                .addBody(BosKeys.PAYLOAD.name(), testInputXml)
                .build();
        exchange.getIn().setBody(mxBrokerMessage);

        mxBrokerMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, contractPartiesAlternateIdsInjectorMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, deliverablePartiesAlternateIdsInjectorMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);


        BosObject inputBosObject = new BosObject(exchange.getExchangeId(),testEventId,testEventName ,testInputXml);
        BosObject processedBosObject = (BosObject)(processBosObjectMock.getExchanges().get(0).getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT));
        Assertions.assertEquals(inputBosObject, processedBosObject);

    }
    @Test
    @Order(3)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testSkipAltIdEnrichment() throws Exception {
        resetMocks();

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);
        contractPartiesAlternateIdsInjectorMock.expectedMessageCount(0);
        deliverablePartiesAlternateIdsInjectorMock.expectedMessageCount(0);

        Exchange exchange = new DefaultExchange(context);

        String testEventName = ObjectType.Contract.toString();
        String testEventId = "Event-1234";
        String testInputXml = files.read(0);
        String familyGroupType = "CURR|FXD|FXD";

        MxBrokerMessage mxBrokerMessage = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader(BosKeys.eventName.name(), testEventName)
                .addHeader(BosKeys.eventId.name(), testEventId)
                .addHeader(BosKeys.FamilyGroupType.name(), familyGroupType)
                .addBody(BosKeys.PAYLOAD.name(), testInputXml)
                .build();
        exchange.getIn().setBody(mxBrokerMessage);

        mxBrokerMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, contractPartiesAlternateIdsInjectorMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, deliverablePartiesAlternateIdsInjectorMock);
    }

    @Test
    @Order(5)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testRetryOspReplyWithSuccess() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("4479458-1","404-334fjkwe","Event-1234")
                .jobDescription(ObjectType.Contract.toString())
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();
        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.RETRY.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);

        ProducerTemplate template = context.createProducerTemplate();
        template.send("direct:ErrorOspResponseMock", exchange);


        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    @Test
    @Order(6)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testToPurgeOspReply() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription(ObjectType.Contract.toString())
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();

        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.ToPurge.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        ProducerTemplate template = context.createProducerTemplate();
        template.send("direct:ErrorOspResponseMock", exchange);


        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);


        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    @Test
    @Order(7)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testDiscardOspReply() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription("Dummy")
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();

        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.DISCARD.toString(),"alias","nickname");

        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        ProducerTemplate template = context.createProducerTemplate();
        template.send("direct:ErrorOspResponseMock", exchange);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);


        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    @Test
    @Order(8)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testRetryErrorOspReplyWithSuccess() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription(ObjectType.Contract.toString())
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();
        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.RETRY.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);

        errorOspResponseMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    @Test
    @Order(9)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testToPurgeErrorOspReply() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription(ObjectType.Contract.toString())
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();

        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.ToPurge.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        ProducerTemplate template = context.createProducerTemplate();
        template.send("direct:ErrorOspResponseMock", exchange);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);

        errorOspResponseMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    @Test
    @Order(10)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testDiscardErrorOspReply() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription(ObjectType.Contract.toString())
                .payload(PayLoadType.MXML.getContentType(), PayLoadType.MXML.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();



        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.DISCARD.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        ProducerTemplate template = context.createProducerTemplate();
        template.send("direct:ErrorOspResponseMock", exchange);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);

        errorOspResponseMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
    }

    /*@Test
    @Order(11)
    @FileResources(files = {"testFiles/Contract/broker-input.xml"},charset="UTF-8")
    public void testRetryAckErrorOspReplyWithSuccess() throws Exception {
        resetMocks();
        OspExceptionMessage ospMessage = OspExceptionMessageBuilder.builder()
                .id("","id","Event-1234")
                .jobDescription(ACK_EVENT_NAME)
                .payload(PayLoadType.EXCEPTION_STACKTRACE.getContentType(), PayLoadType.EXCEPTION_STACKTRACE.getGrammar(), InputOutput.INPUT,1,true,files.read(0).getBytes())
                .build();

        OspExceptionResponse ospResponse = new OspExceptionResponse(ospMessage, OspAction.RETRY.toString(),"alias","nickname");
        Exchange exchange = new DefaultExchange(context);
        exchange.getIn().setBody(ospResponse);

        processBosObjectMock.expectedMessageCount(0);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(0);
        waitingForAckOspMock.expectedMessageCount(0);
        removeWaitingForAckEntryFromOspMock.expectedMessageCount(1);

        errorOspResponseMock.send(exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, waitingForAckOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, removeWaitingForAckEntryFromOspMock);
    }*/



    @Test
    @Order(13)
    public void activateEnableEventsFlag() {
        context.createProducerTemplate().send(String.format("controlbus:route?routeId=%s&action=start", MXBROKER_EVENT_LISTENER), new DefaultExchange(context));
    }

    @Test
    @Order(14)
    @FileResources(files = {"testFiles/Event/event-input.xml"},charset="UTF-8")
    public void testEventBos() throws Exception {
        resetMocks();

        processBosObjectMock.expectedMessageCount(1);
        errorOspMock.expectedMessageCount(0);
        oubtoundJmsMock.expectedMessageCount(1);
        contractPartiesAlternateIdsInjectorMock.expectedMessageCount(1);
        deliverablePartiesAlternateIdsInjectorMock.expectedMessageCount(0);

        Exchange exchange = new DefaultExchange(context);

        String testEventName = ObjectType.Event.toString();
        String testEventId = "Event-1234";
        String testInputXml = files.read(0);

        MxBrokerMessage mxBrokerMessage = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader(BosKeys.eventName.name(), testEventName)
                .addHeader(BosKeys.eventId.name(), testEventId)
                .addBody(BosKeys.PAYLOAD.name(), testInputXml)
                .build();
        exchange.getIn().setBody(mxBrokerMessage);
        context.createProducerTemplate().send("direct:MxBrokerEventMock", exchange);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, errorOspMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, oubtoundJmsMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, contractPartiesAlternateIdsInjectorMock);
        assertIsSatisfied(30L, TimeUnit.SECONDS, deliverablePartiesAlternateIdsInjectorMock);

        BosObject inputBosObject = new BosObject(exchange.getExchangeId(), testEventId, testEventName, testInputXml);
        BosObject processedBosObject = (BosObject) (processBosObjectMock.getExchanges().get(0).getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT));
        Assertions.assertEquals(inputBosObject, processedBosObject);

    }

    @Test
    @Order(15)
    @FileResources(files = {"testFiles/Contract/broker-input.xml", "testFiles/Contract/broker-input-v2.xml"},charset="UTF-8")
    public void testFilterContractV2() throws InterruptedException {
        resetMocks();
        processBosObjectMock.expectedMessageCount(1);

        String testEventName = ObjectType.Contract.toString();
        MxBrokerMessage contractV1 = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader("EventName",testEventName)
                .addHeader("eventId", "Event-1234")
                .addBody("PAYLOAD", files.read(0))
                .build();
        context.createProducerTemplate().sendBody("direct:MxBrokerMock", contractV1);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);

        resetMocks();
        processBosObjectMock.expectedMessageCount(0);

        MxBrokerMessage contractV2 = MxBrokerMessageBuilder.newBuilder()
                .addEventName(testEventName)
                .addHeader(BosKeys.eventName.name(),testEventName)
                .addHeader(BosKeys.eventId.name(), "Event-1234")
                .addBody(BosKeys.PAYLOAD.name(), files.read(1))
                .build();
        context.createProducerTemplate().sendBody("direct:MxBrokerMock", contractV2);

        assertIsSatisfied(30L, TimeUnit.SECONDS, processBosObjectMock);
        context.stop();
    }

}