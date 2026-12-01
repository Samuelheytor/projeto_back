package com.ecocuiaba.exception;

public class CompanyNotEligibleException extends BusinessRuleException {

    public CompanyNotEligibleException(String reason) {
        super("Company not eligible: " + reason, "COMPANY_NOT_ELIGIBLE");
    }
}