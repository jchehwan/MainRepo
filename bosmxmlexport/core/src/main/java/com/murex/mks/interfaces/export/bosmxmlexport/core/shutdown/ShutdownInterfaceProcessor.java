package com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown; /**
 *  Copyright Murex S.A.S., 2003-2019. All Rights Reserved.
 * 
 *  This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 *  express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */

import murex.connectivity.core.component.LifecycleManagement;
import murex.connectivity.core.configuration.ConfigProperty;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;


public class ShutdownInterfaceProcessor implements Processor {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers 
    //~ ----------------------------------------------------------------------------------------------------------------

    private static final Logger LOGGER = LoggerFactory.getLogger(ShutdownInterfaceProcessor.class);

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields 
    //~ ----------------------------------------------------------------------------------------------------------------

    @Inject
    @ConfigProperty(name = "shutdown.timeout", defaultValue = "300")
    private Integer shutdownTimeout;

    @Inject
    private LifecycleManagement lifecycleManagement;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void process(Exchange exchange) throws Exception {
        CamelContext camelContext = exchange.getContext();
        LOGGER.warn("Shutting down the interface");
        exchange.setRollbackOnly(true);
        camelContext.getShutdownStrategy().setTimeout(shutdownTimeout);
        lifecycleManagement.shutdown();
    }
}
