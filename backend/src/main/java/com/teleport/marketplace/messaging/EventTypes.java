package com.teleport.marketplace.messaging;

public final class EventTypes {
    
    private EventTypes() {}
    
    public static final class RFQ {
        public static final String CREATED = "rfq.created";
        public static final String UPDATED = "rfq.updated";
        public static final String BID_RECEIVED = "rfq.bid.received";
        public static final String BID_ACCEPTED = "rfq.bid.accepted";
        public static final String CLOSED = "rfq.closed";
    }
    
    public static final class SHIPMENT {
        public static final String CREATED = "shipment.created";
        public static final String STATUS_CHANGED = "shipment.status.changed";
        public static final String DELIVERED = "shipment.delivered";
        public static final String DOCUMENT_UPLOADED = "shipment.document.uploaded";
    }
    
    public static final class USER {
        public static final String REGISTERED = "user.registered";
        public static final String VERIFIED = "user.verified";
        public static final String PASSWORD_CHANGED = "user.password.changed";
        public static final String LOGIN_SUCCESS = "user.login.success";
        public static final String LOGIN_FAILED = "user.login.failed";
    }
    
    public static final class ESCROW {
        public static final String CREATED = "escrow.created";
        public static final String FUNDED = "escrow.funded";
        public static final String RELEASED = "escrow.released";
        public static final String DISPUTED = "escrow.disputed";
    }
    
    public static final class DOCUMENT {
        public static final String UPLOADED = "document.uploaded";
        public static final String VERIFIED = "document.verified";
        public static final String REJECTED = "document.rejected";
    }
    
    public static final class NOTIFICATION {
        public static final String EMAIL = "notification.email";
        public static final String SMS = "notification.sms";
        public static final String PUSH = "notification.push";
    }
    
    public static final class AUDIT {
        public static final String ACTION_LOGGED = "audit.action.logged";
        public static final String SECURITY_EVENT = "audit.security.event";
    }
    
    public static final class TRADE_SCORE {
        public static final String RECALCULATE = "trade.score.recalculate";
        public static final String UPDATED = "trade.score.updated";
    }
}
