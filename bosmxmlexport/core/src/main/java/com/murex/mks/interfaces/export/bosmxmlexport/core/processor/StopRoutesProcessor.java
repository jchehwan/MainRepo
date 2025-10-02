package com.murex.mks.interfaces.export.bosmxmlexport.core.processor;

import com.murex.mks.interfaces.export.bosmxmlexport.core.BosmxmlexportManagedInterface;
import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

public class StopRoutesProcessor implements Processor {

    protected Logger log = LoggerFactory.getLogger(BosmxmlexportManagedInterface.class.getName());
    @Inject
    private PropertiesLoader bosmxmlexportPropertiesLoader;
    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void process(Exchange exchange) {
        final CamelContext camelContext = exchange.getContext();

        Thread shutdownThread = new Thread(() -> {
            Thread.currentThread().setName("ShutdownThread");
            try {
                camelContext.stop();
            } catch (Exception e) {
                log.error("Error during shutdown", e);
            }
        });
        shutdownThread.start();
    }
}