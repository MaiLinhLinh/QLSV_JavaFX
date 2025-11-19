package org.example.demoqlsv;

public class SinhVien {
    private String maSV;
    private String hoTen;
    private String lop;
    private double gpa;

    public SinhVien(String maSV, String hoTen, String lop, double gpa) {
        this.maSV = maSV;
        this.hoTen = hoTen;
        this.lop = lop;
        this.gpa = gpa;
    }


    public String getMaSV() {
        return maSV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public String getLop() {
        return lop;
    }

    public double getGpa() {
        return gpa;
    }
}

