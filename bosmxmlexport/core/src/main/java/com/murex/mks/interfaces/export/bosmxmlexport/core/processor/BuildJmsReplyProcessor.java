package com.murex.mks.interfaces.export.bosmxmlexport.core.processor;

import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import com.murex.mks.interfaces.export.bosmxmlexport.core.exchange.BosObject;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import javax.inject.Inject;

import static com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface.*;

public class BuildJmsReplyProcessor implements Processor {

    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void process(Exchange exchange) {
        BosObject bosObject = (BosObject)exchange.getProperty(PROPERTY_BOSMXMLEXCHANGE_OBJECT);

        exchange.getIn().setHeader(JMS_CORR_ID_HEADER_NAME, bosObject.getMessageId());
        exchange.getIn().setHeader(JMS_REPLY_TO_HEADER_NAME,bosmxmlexportPropertiesLoader.getJmsInboundQueue());
        exchange.getIn().setHeader(PROPERTY_JMS_EVENT_ID, bosObject.getEventId());
        exchange.getIn().setHeader(PROPERTY_JMS_EVENT_NAME, bosObject.getEventName());
        exchange.getIn().setHeader(PROPERTY_JMS_OBJECT_VERSION, bosObject.getObjectVersion());
        exchange.getIn().setHeader(PROPERTY_OBJECT_ID, bosObject.getObjectId()); //TODO: overwriting header used in logs
        exchange.getIn().setBody(bosObject.getXmlBody());

    }
}

