package com.stommarket24.domain;

import jakarta.persistence.Embeddable;

/** One product characteristic, e.g. "Working time" = "~4 h". */
@Embeddable
public class Spec {
    private String ru;
    private String hy;
    private String en;
    private String ka;
    private String value;

    public Spec() {}
    public Spec(String ru, String hy, String en, String value) { this.ru = ru; this.hy = hy; this.en = en; this.value = value; }

    public String getRu() { return ru; }
    public void setRu(String ru) { this.ru = ru; }
    public String getHy() { return hy; }
    public void setHy(String hy) { this.hy = hy; }
    public String getEn() { return en; }
    public void setEn(String en) { this.en = en; }
    public String getKa() { return ka; }
    public void setKa(String ka) { this.ka = ka; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
