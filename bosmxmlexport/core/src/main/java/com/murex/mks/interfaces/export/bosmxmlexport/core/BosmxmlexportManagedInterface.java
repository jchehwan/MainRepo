/**
 * Copyright Murex S.A.S., 2003-2013. All Rights Reserved.
 * <p>
 * This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 * express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */
package com.murex.mks.interfaces.export.bosmxmlexport.core;

import com.murex.connectivity.api.osp.OspExceptionFilterHeaders;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.NextAction;
import com.murex.mks.interfaces.export.bosmxmlexport.core.jms.ReadJmsBbgProcessor;
import com.murex.mks.interfaces.export.bosmxmlexport.core.osp.CreateExceptionOspRequestProcessor;
import com.murex.mks.interfaces.export.bosmxmlexport.core.osp.ReadOspResponseProcessor;
import com.murex.mks.interfaces.export.bosmxmlexport.core.predicate.DoAltIdEnrichment;
import com.murex.mks.interfaces.export.bosmxmlexport.core.predicate.DoSkipEventExport;
import com.murex.mks.interfaces.export.bosmxmlexport.core.processor.*;
import com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.ShutdownInterfaceProcessor;
import com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.counter.IncreaseErrorCounter;
import com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.counter.ResetErrorCounter;
import com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.predicate.HasTooManyConsecutiveErrors;
import com.murex.mks.interfaces.export.bosmxmlexport.core.transformation.contract.ContractVersion1;
import murex.connectivity.core.bo.exception.BusinessObjectNotFoundException;
import murex.connectivity.core.common.cdi.validator.StartupValidator;
import murex.connectivity.core.component.ManagedInterfaceContext;
import org.apache.camel.CamelContext;
import org.apache.camel.LoggingLevel;
import org.apache.camel.Predicate;
import org.apache.camel.builder.PredicateBuilder;
import org.apache.camel.builder.RouteBuilder;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.jms.JmsComponentFactory.BOSMXMLEXPORT_JMS;

@ApplicationScoped
public class BosmxmlexportManagedInterface extends RouteBuilder {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------
    public static final String JMS_QUEUE = ":queue:";
    public static final String JMS_URI = BOSMXMLEXPORT_JMS + JMS_QUEUE;
    public static final String JMS_CORR_ID_HEADER_NAME = "JMSCorrelationID";
    public static final String JMS_REPLY_TO_HEADER_NAME = "JMSReplyTo";
    public static final String PROPERTY_BOSMXMLEXCHANGE_OBJECT = "bosMxmlExchangeObject";
    public static final String PROPERTY_TARGET_CORRELATIONID = "targetObjectId";//normally correlation id
    public static final String PROPERTY_JMS_EVENT_ID = "eventId";
    public static final String PROPERTY_JMS_EVENT_NAME = "eventName";
    public static final String PROPERTY_OBJECT_ID = "ObjectId";
    public static final String PROPERTY_JMS_OBJECT_VERSION = "objectVersion";
    public static final String PROPERTY_ERROR_STACK = "errorStack";
    public static final String NEXT_ACTION = "nextAction";
    public static final String JMS_ROUTE_ID = "sendBosObjectToJMS";
    public static final String MXBROKER_CONTRACT_LISTENER = "BrokerContractListener";
    public static final String MXBROKER_EVENT_LISTENER = "BrokerEventListener";
    public static final String PROPERTY_BOS_EVENT_ID = "bosEventId";
    private static final Predicate CONTRACT_V1 = new ContractVersion1();
    public static final String PROPERTY_EVENT_TYPE = "eventType";
    @Inject
    private ReadBosEventProcessor readBosEventProcessor;
    @Inject
    private ReadJmsBbgProcessor readJmsBbgProcessor;
    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;
    @Inject
    private CreateExceptionOspRequestProcessor createExceptionOspRequestProcessor;
    @Inject
    private ReadOspResponseProcessor readOspResponseProcessor;
    @Inject
    private BuildJmsReplyProcessor buildJmsReplyProcessor;
    @Inject
    private StopRoutesProcessor stopRoutesProcessor;
    @Inject
    private ManagedInterfaceContext managedInterfaceContext;
    @Inject
    private DoSkipEventExport doSkipEventExport;

    @Inject
    private DoAltIdEnrichment doAltIdEnrichment;
    @Inject
    private CamelContext camelContext;

    @Inject
    private ShutdownInterfaceProcessor shutdownInterfaceProcessor;

    @Inject
    private HasTooManyConsecutiveErrors hasTooManyConsecutiveErrors;

    @Inject
    private ResetErrorCounter resetErrorCounter;

    @Inject
    private IncreaseErrorCounter increaseErrorCounter;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void configure() {
        //setShutdownStrategy();
        //J-

        onException(Exception.class, BusinessObjectNotFoundException.class)
                .handled(true)
                .process(increaseErrorCounter)
                .setProperty(PROPERTY_ERROR_STACK, simple("${exception.stacktrace}"))
                .log(LoggingLevel.ERROR, "Exception occured in ${exchangeProperty.bosEventId} with object ID : ${exchangeProperty.ObjectId}" + System.lineSeparator() + "Exception thrown:" + System.lineSeparator() + "${exception.stacktrace}")
                .to("direct:sendToErrorOsp");

        from("mxbroker:" + managedInterfaceContext.getNickname() + "ExportMainListener?messageSelector={{bosmxmlexport.messageSelector}}&concurrentConsumers={{bosmxmlexport.main.mxbroker.consumers}}").routeId(MXBROKER_CONTRACT_LISTENER).startupOrder(14) // get event from mxbroker
                .process(readBosEventProcessor).id("Reading Contract MxML from BOS")
                .choice()
                    .when(PredicateBuilder.constant(isEnableEvents()))
                        .choice()
                            .when(CONTRACT_V1)
                                .to("direct:sendBosObjectToJMS")
                            .otherwise()
                                .log(LoggingLevel.INFO, "Ignoring contract update with v>1 for event ID : ${exchangeProperty.bosEventId} with object ID : ${exchangeProperty.ObjectId}").id("Ignoring contract update with v>1")
                        .endChoice()
                    .otherwise()
                        .to("direct:sendBosObjectToJMS")
                .end();

        from("mxbroker:eventExportListener?messageSelector=EventName='Event'&concurrentConsumers={{bosmxmlexport.event.mxbroker.consumers}}").routeId(MXBROKER_EVENT_LISTENER).startupOrder(13)
                .autoStartup(isEnableEvents())
                .process(readBosEventProcessor)
                .filter(doSkipEventExport).id("Reading Event MxML from BOS")
                .to("direct:processBosObject")
                .end();




        from("direct:sendBosObjectToJMS").routeId(JMS_ROUTE_ID).startupOrder(6)
                .process(buildJmsReplyProcessor)
                .to(getOutboundUri()).id("Message Sent To Jms Endpoint")
                .log(LoggingLevel.INFO, "Message with event ID : ${exchangeProperty.bosEventId} and ObjectId ${exchangeProperty.ObjectId} sent to JMS Endpoint")
                .process(resetErrorCounter)
                .end();

        from("murex:osp?platform={{bosmxmlexport.mxmlexchange.platform}}&nickname={{bosmxmlexport.mxmlexchange.nickname}}&filter=" + OspExceptionFilterHeaders.INTERFACE_NICKNAME + "='" + managedInterfaceContext.getNickname() + "'&taskName={{bosmxmlexport.mxmlexchange.errorQueueName}}").startupOrder(9)
                .routeId("ProcessErrorOspResponse")
                .to("direct:processOspResponse")
                .end();

        from("direct:processOspResponse").routeId("ProcessOspResponse").startupOrder(8)
                .process(readOspResponseProcessor).id("New message from OSP")
                .choice()
                    .when(exchangeProperty(NEXT_ACTION).isEqualTo(NextAction.DISCARD))
                        .log("Discarding message with event ID : ${exchangeProperty.bosEventId} and ObjectId : ${exchangeProperty.ObjectId}").id("Message Discarded")
                    .endChoice()
                    .when(exchangeProperty(NEXT_ACTION).isEqualTo(NextAction.RETRY_BOS))
                        .log("Reprocess message with event ID : ${exchangeProperty.bosEventId} and ObjectId : ${exchangeProperty.ObjectId}").id("Message Retry")
                        .to("direct:processBosObject")
                    .endChoice()
                    .when(exchangeProperty(NEXT_ACTION).isEqualTo(NextAction.RETRY_ERROR))
                        .log("Unable to Retry ERROR message with event ID : ${exchangeProperty.bosEventId} and ObjectId : ${exchangeProperty.ObjectId}").id("Unable to Retry")
                    .endChoice()
                .end();


        from("direct:sendToErrorOsp").routeId("SendToErrorOspRoute").startupOrder(1)
                .process(createExceptionOspRequestProcessor)
                .to("murex:osp?platform={{bosmxmlexport.mxmlexchange.platform}}&nickname={{bosmxmlexport.mxmlexchange.nickname}}&taskName={{bosmxmlexport.mxmlexchange.errorQueueName}}").id("Message sent to OSP")
                .log(LoggingLevel.INFO,"Message with event ID : ${exchangeProperty.bosEventId} and ObjectId ${exchangeProperty.ObjectId} send to Osp");
    }

    private boolean isEnableEvents() {
        return bosmxmlexportPropertiesLoader.isEnableEvents();
    }


    @StartupValidator
    public void validateJmsProperties() {
        if ("jms".equalsIgnoreCase(bosmxmlexportPropertiesLoader.getJmsConnectionType())) {
            bosmxmlexportPropertiesLoader.validate();
        }
    }

    public String getOutboundUri() {
        if ("jms".equalsIgnoreCase(bosmxmlexportPropertiesLoader.getJmsConnectionType())) {
            return JMS_URI + bosmxmlexportPropertiesLoader.getJmsOutboundQueue();
        } else {
            return "file://{{bosmxmlexport.output.folder}}";
        }
    }

    public String getInboundUri() {
        if ("jms".equalsIgnoreCase(bosmxmlexportPropertiesLoader.getJmsConnectionType())) {
            return JMS_URI + bosmxmlexportPropertiesLoader.getJmsInboundQueue();
        } else {
            return "file://{{bosmxmlexport.inbound.folder}}";
        }
    }
   /* private void setShutdownStrategy() {
        try {
            camelContext.getShutdownStrategy().setShutdownNowOnTimeout(true);
            camelContext.getShutdownStrategy().setShutdownRoutesInReverseOrder(true);
            camelContext.getShutdownStrategy().setTimeUnit(TimeUnit.SECONDS);
            camelContext.getShutdownStrategy().setTimeout(30);
        } catch (Exception e) {
            log.warn("An error occurred while shutting down the camel context.", e);
        } */
    }
