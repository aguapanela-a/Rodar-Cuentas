package com.example.midliquidacion.dominio.modelos;

public class Usuario {
    private String cedula;
    private String primer_nombre;

    public Usuario(String cedula, String primer_nombre) {
        this.cedula = cedula;
        this.primer_nombre = primer_nombre;
    }

    // Getters and setters
    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getPrimer_nombre() {
        return primer_nombre;
    }

    public void setPrimer_nombre(String primer_nombre) {
        this.primer_nombre = primer_nombre;
    }
}
