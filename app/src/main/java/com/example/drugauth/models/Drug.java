package com.example.drugauth.models;

public class Drug {
    public String name;
    public String nafdac;
    public String composition;
    public String dosageForm;
    public String applicant;
    public String manufacturer;
    public String approvalDate;
    public String expiryDate;

    public Drug() {}

    public boolean matchesQuery(String q) {
        if (q == null || q.trim().isEmpty()) return false;
        String s = q.trim().toLowerCase();
        return (name != null && name.toLowerCase().contains(s)) ||
                (nafdac != null && nafdac.toLowerCase().contains(s)) ||
                (composition != null && composition.toLowerCase().contains(s)) ||
                (manufacturer != null && manufacturer.toLowerCase().contains(s)) ||
                (applicant != null && applicant.toLowerCase().contains(s));
    }
}
