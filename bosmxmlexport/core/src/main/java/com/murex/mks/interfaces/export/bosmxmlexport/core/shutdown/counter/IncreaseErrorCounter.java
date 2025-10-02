package com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.counter; /**
 *  Copyright Murex S.A.S., 2003-2019. All Rights Reserved.
 *
 *  This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 *  express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */

import com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.controller.RetryController;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import javax.inject.Inject;


public class IncreaseErrorCounter implements Processor {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------

    @Inject
    public RetryController retryController;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    @Override
    public void process(Exchange exchange) throws Exception {
        retryController.incrementErrorCount();
    }

}
