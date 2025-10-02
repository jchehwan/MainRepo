package com.murex.mks.interfaces.export.bosmxmlexport.core.monitoring;

import murex.connectivity.core.monitoring.MonitoringContext;
import murex.connectivity.core.monitoring.MonitoringEvent;
import murex.connectivity.core.monitoring.Node;

import javax.enterprise.event.Observes;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;


public class ManagedInterfaceMonitoringBean {

    void updateStatusReadBosContractProcessor(@Observes @Node("*Reading Contract MxML from BOS*") MonitoringContext context) {

        context.event().field(MonitoringConstant.PAYLOAD_LABEL,"Contract.xml");
        context.event().field(MonitoringConstant.PAYLOAD_FORMAT,"XML");
        context.event().field(MonitoringConstant.OBJECT_TYPE,context.exchange().getProperty(PROPERTY_EVENT_TYPE)!= null ? context.exchange().getProperty(PROPERTY_EVENT_TYPE).toString() : "");
        context.event().field(MonitoringConstant.INTERNAL_ID,context.exchange().getProperty(PROPERTY_OBJECT_ID)!= null ? context.exchange().getProperty(PROPERTY_OBJECT_ID).toString() : "");
        context.event().field(MonitoringConstant.EXTERNAL_ID,context.exchange().getProperty(PROPERTY_BOS_EVENT_ID)!= null ? context.exchange().getProperty(PROPERTY_BOS_EVENT_ID).toString() : "");
        context.event()
                .status(MonitoringEvent.Status.INFLIGHT);
    }

    void updateStatusReadBosEventProcessor(@Observes @Node("*Reading Event MxML from BOS*") MonitoringContext context) {

        context.event().field(MonitoringConstant.PAYLOAD_LABEL,"Contract.xml");
        context.event().field(MonitoringConstant.PAYLOAD_FORMAT,"XML");
        context.event().field(MonitoringConstant.OBJECT_TYPE,context.exchange().getProperty(PROPERTY_EVENT_TYPE)!= null ? context.exchange().getProperty(PROPERTY_EVENT_TYPE).toString() : "");
        context.event().field(MonitoringConstant.INTERNAL_ID,context.exchange().getProperty(PROPERTY_OBJECT_ID)!= null ? context.exchange().getProperty(PROPERTY_OBJECT_ID).toString() : "");
        context.event().field(MonitoringConstant.EXTERNAL_ID,context.exchange().getProperty(PROPERTY_BOS_EVENT_ID)!= null ? context.exchange().getProperty(PROPERTY_BOS_EVENT_ID).toString() : "");
        context.event()
                .status(MonitoringEvent.Status.INFLIGHT);
    }

    void updateStatusIgnoringContract(@Observes @Node("*Ignoring contract update with v>1*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.DISCARD);
    }

    void updateStatusTooManyConsecutiveError(@Observes @Node("*Too Many Consecutive Errors : Interface Shutdown*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.ERROR);
    }

    void updateStatusMessageDiscarded(@Observes @Node("*Message Discarded*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.DISCARD);
    }
    void updateStatusMessageRetry(@Observes @Node("*Message Retry*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.INFLIGHT);
    }
    void updateStatusUnableToRetry(@Observes @Node("*Unable to Retry*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.ERROR);
    }

    void updateStatusNewMessageFromOsp(@Observes @Node("*New message from OSP*") MonitoringContext context) {

        context.event().field(MonitoringConstant.PAYLOAD_LABEL,"Contract.xml");
        context.event().field(MonitoringConstant.PAYLOAD_FORMAT,"XML");
        context.event().field(MonitoringConstant.OBJECT_TYPE,context.exchange().getProperty(PROPERTY_EVENT_TYPE)!= null ? context.exchange().getProperty(PROPERTY_EVENT_TYPE).toString() : "");
        context.event().field(MonitoringConstant.INTERNAL_ID,context.exchange().getProperty(PROPERTY_OBJECT_ID)!= null ? context.exchange().getProperty(PROPERTY_OBJECT_ID).toString() : "");
        context.event().field(MonitoringConstant.EXTERNAL_ID,context.exchange().getProperty(PROPERTY_BOS_EVENT_ID)!= null ? context.exchange().getProperty(PROPERTY_BOS_EVENT_ID).toString() : "");
        context.event()
                .status(MonitoringEvent.Status.INFLIGHT);
    }

    void updateStatusMessageSentToOSP(@Observes @Node("*Message sent to OSP*") MonitoringContext context) {
        context.event().field(MonitoringConstant.PAYLOAD_LABEL,"OspExceptionMessage.xml");
        context.event().field(MonitoringConstant.PAYLOAD_FORMAT,"XML");
        context.event().field(MonitoringConstant.OBJECT_TYPE,context.exchange().getProperty(PROPERTY_EVENT_TYPE)!= null ? context.exchange().getProperty(PROPERTY_EVENT_TYPE).toString() : "");
        context.event().field(MonitoringConstant.INTERNAL_ID,context.exchange().getProperty(PROPERTY_OBJECT_ID)!= null ? context.exchange().getProperty(PROPERTY_OBJECT_ID).toString() : "");
        context.event().field(MonitoringConstant.EXTERNAL_ID,context.exchange().getProperty(PROPERTY_BOS_EVENT_ID)!= null ? context.exchange().getProperty(PROPERTY_BOS_EVENT_ID).toString() : "");

        context.event()
                .status(MonitoringEvent.Status.ERROR);
    }

    void updateStatusMessageSentToJmsEndpoint(@Observes @Node("*Message Sent To Jms Endpoint*") MonitoringContext context) {
        context.event()
                .status(MonitoringEvent.Status.SUCCESS);
    }

}
