package com.sri.airfp.model;


import java.util.Date;
import java.util.List;

public class EmailDocument {
    public String messageId;
    public String subject;
    public String from;
    public List<String> to;
    public Date receivedDate;

    public String plainText;      // cleaned plain text
    public String htmlText;       // raw/cleaned html
    public List<Table> tables;    // extracted HTML tables
    public List<AttachmentData> attachments; // extracted attachment metadata + text
}
