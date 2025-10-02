package com.murex.mks.interfaces.export.bosmxmlexport.core.exchange;

public enum NextAction {
    /*ToPurge is needed as it is the default behavior of the  removeEntry method*/
    RETRY_ACK, RETRY_BOS, RETRY_ERROR, DISCARD;
}
