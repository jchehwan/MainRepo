package com.murex.mks.interfaces.export.bosmxmlexport.core.osp;

public enum PayLoadType {
    EXCEPTION_STACKTRACE("ERR.XML", "EXCEPTION_STACKTRACE.DTD"),TRADE_REP_ERROR("ERR.XML", "evs_ans_err.DTD"),MXML("RES.XML", "MXML.DTD"),BEAN("RES.XML", "BEAN.DTD"),INPUT_XML("RES.XML", "INPUTXML.DTD");

    private String contentType;
    private String grammar;

    PayLoadType(String contentType, String grammar) {
        this.contentType=contentType;
        this.grammar=grammar;
    }


    public String getContentType() {
        return contentType;
    }

    public String getGrammar() {
        return grammar;
    }
}
