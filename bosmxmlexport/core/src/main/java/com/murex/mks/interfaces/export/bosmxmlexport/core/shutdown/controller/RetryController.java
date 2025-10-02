package com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.controller; /**
 *  Copyright Murex S.A.S., 2003-2019. All Rights Reserved.
 *
 *  This software program is proprietary and confidential to Murex S.A.S and its affiliates ("Murex") and, without limiting the generality of the foregoing reservation of rights, shall not be accessed, used, reproduced or distributed without the
 *  express prior written consent of Murex and subject to the applicable Murex licensing terms. Any modification or removal of this copyright notice is expressly prohibited.
 */

import com.murex.mks.interfaces.export.bosmxmlexport.core.common.PropertiesLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class RetryController {

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Static fields/initializers
    //~ ----------------------------------------------------------------------------------------------------------------

    private static final Logger LOGGER = LoggerFactory.getLogger(RetryController.class);

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Instance fields
    //~ ----------------------------------------------------------------------------------------------------------------

    private String ERROR = "__ERROR__";
    @Inject
    private PropertiesLoader propertiesLoader;

    @Inject
    private RetryCountRepository retryCountRepository;

    //~ ----------------------------------------------------------------------------------------------------------------
    //~ Methods
    //~ ----------------------------------------------------------------------------------------------------------------

    //Tradeoff on synchronized, synchronizing on the full method ensure consistent write.
    //public synchronized void increment(String correlationId)
    public void increment(String correlationId) {
        int count = getCount(correlationId);
        int countNew = count + 1;
        LOGGER.warn("Setting number of consecutive error to " + countNew);
        retryCountRepository.put(correlationId, countNew);
    }

    public Integer getErrorCount() {
        Integer result = retryCountRepository.get(ERROR);
        if (result == null) {
            result = 0;
        }
        return result;
    }

    public synchronized void incrementErrorCount() {
        increment(ERROR);
    }

    public synchronized void resetErrorCount() {
        retryCountRepository.put(ERROR, 0);
    }

    public boolean isErrorCountExceeded() {
        int count = getErrorCount();
        boolean result = count >= propertiesLoader.getMaxErrorCount();
        if(count > 0){
            LOGGER.info("The number of consecutive error is : " + count);
        }
        return result;
    }

    private Integer getCount(String correlationId) {
        if (correlationId == null) {
            throw new IllegalArgumentException("correlationId cannot be null");
        }
        Integer result = retryCountRepository.get(correlationId);
        if (result == null) {
            result = 0;
        }
        return result;
    }

}
