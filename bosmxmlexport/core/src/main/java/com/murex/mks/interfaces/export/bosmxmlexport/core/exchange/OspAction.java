package com.murex.mks.interfaces.export.bosmxmlexport.core.exchange;

public enum OspAction {
    /*ToPurge is needed as it is the default behavior of the  removeEntry method*/
    ToPurge , RETRY, DISCARD;
}
