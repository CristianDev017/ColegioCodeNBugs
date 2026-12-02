package colegio.model;

public class FichaMedica {

    private int idFicha;
    private int idEstudiante;
    private String alergias;
    private String condiciones;
    private String contactoEmergencia;
    private String telefonoEmergencia;

    public FichaMedica(int idFicha, int idEstudiante, String alergias,
                       String condiciones, String contactoEmergencia,
                       String telefonoEmergencia) {

        this.idFicha = idFicha;
        this.idEstudiante = idEstudiante;
        this.alergias = alergias;
        this.condiciones = condiciones;
        this.contactoEmergencia = contactoEmergencia;
        this.telefonoEmergencia = telefonoEmergencia;
    }

    public int getIdFicha() {
        return idFicha;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public String getAlergias() {
        return alergias;
    }

    public String getCondiciones() {
        return condiciones;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public String getTelefonoEmergencia() {
        return telefonoEmergencia;
    }
}