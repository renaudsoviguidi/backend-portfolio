package com.gestion.admin_portfolio.emails;

import lombok.Data;

@Data
public class EmailModel {
    // Data members
    private String recipient;
    private String msgBody;
    private String subject;
    private String attachment;
}
