package com.example.btl_tbdd;

public class NhomViec {
    private int maNhom;
    private String tenNhom;
    private String moTa;

    public NhomViec(int maNhom, String tenNhom, String moTa) {
        this.maNhom = maNhom;
        this.tenNhom = tenNhom;
        this.moTa = moTa;
    }

    public int getMaNhom() {
        return maNhom;
    }

    public void setMaNhom(int maNhom) {
        this.maNhom = maNhom;
    }

    public String getTenNhom() {
        return tenNhom;
    }

    public void setTenNhom(String tenNhom) {
        this.tenNhom = tenNhom;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}

