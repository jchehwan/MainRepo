package com.murex.mks.interfaces.export.bosmxmlexport.core.jms;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

public class ReadJmsBbgProcessor implements Processor {

    public static final String TRADE_ID_CODE = "tradeIdCode";
    public static final String TRADE_NUMBER = "tradeNumber";
    public static final String ACK_STATUS = "ack_status";
    public static final String BBG_NAK_MESSAGE = "BbgNak_message";
    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());
    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void process(Exchange exchange) {

        String body = exchange.getIn().getBody(String.class);

        String status = exchange.getContext().resolveLanguage("xpath").createExpression("/object/status/text()").evaluate(exchange, String.class);
        String tradeIdCode = exchange.getContext().resolveLanguage("xpath").createExpression("/object/tradeIdCode/text()").evaluate(exchange, String.class);
        String tradeNumber = exchange.getContext().resolveLanguage("xpath").createExpression("/object/tradeNumber/text()").evaluate(exchange, String.class);
        String message = exchange.getContext().resolveLanguage("xpath").createExpression("/object/message/text()").evaluate(exchange, String.class);

        exchange.setProperty(TRADE_ID_CODE, tradeIdCode);
        exchange.setProperty(TRADE_NUMBER, tradeNumber);
        exchange.setProperty(ACK_STATUS, status);
        exchange.setProperty(BBG_NAK_MESSAGE, message);


        if((tradeIdCode.equals("")) && (tradeNumber.equals(""))){
            log.warn("A blank ACK has been received from Bloomberg");
        }else{
            log.info("Message received from BBG with tradeid " + tradeIdCode + " and trade number " + tradeNumber + " Status : " + status + System.lineSeparator() +  body);
        }
    }
}
