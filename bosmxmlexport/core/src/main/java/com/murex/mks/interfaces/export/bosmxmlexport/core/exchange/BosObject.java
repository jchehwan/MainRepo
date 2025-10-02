package com.murex.mks.interfaces.export.bosmxmlexport.core.exchange;

public class BosObject {
    private String messageId;
    private String eventId;
    private String eventName;
    private String xmlBody;
    private String objectId;
    private String objectVersion;


    private String familyGroupType;

    public BosObject(String exchangeId, String eventId, String eventName, String xmlBody) {
        this.messageId = exchangeId;
        this.eventName = eventName;
        this.eventId = eventId;
        this.xmlBody = xmlBody;
    }

    public BosObject(String exchangeId, String eventId, String eventName, String xmlBody, String objectId, String objectVersion,String familyGroupType) {
        this(exchangeId,eventId,eventName,xmlBody);
        this.objectId = objectId;
        this.objectVersion = objectVersion;
        this.familyGroupType=familyGroupType;
    }

    private boolean equals(BosObject obj) {
        return (this.eventId == obj.eventId && this.eventName == obj.eventName && this.xmlBody == obj.xmlBody);
    }

    @Override
    public boolean equals(Object anObject) {
        if (this == anObject) {
            return true;
        }
        if (anObject instanceof BosObject) {
            return this.equals((BosObject)anObject);
        }
        return false;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getObjectId() {
        return objectId;
    }

    public String getObjectVersion() {
        return objectVersion;
    }

    public String getXmlBody() {
        return xmlBody;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public void setObjectVersion(String objectVersion) {
        this.objectVersion = objectVersion;
    }

    public void setXmlBody(String xmlBody) {
        this.xmlBody = xmlBody;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getFamilyGroupType() {
        return familyGroupType;
    }

    public void setFamilyGroupType(String familyGroupType) {
        this.familyGroupType = familyGroupType;
    }
}
