package com.nickdev.mensajesapsti_go.data.model;
import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.SerializedName;

public class Estudiante implements Parcelable {
    private int id;
    private String nombres;
    private String apellidos;
    private String correo;
    // URL o path local de la foto de perfil (no existe en la BD, es para el frontend)
    @SerializedName("fotoUrl")
    private String profileImageUrl;




    public Estudiante(int id, String nombres, String apellidos, String correo, String profileImageUrl) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.profileImageUrl = profileImageUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getFullName() { return nombres + " " + apellidos; }

    protected Estudiante(Parcel in) {
        id = in.readInt();
        nombres = in.readString();
        apellidos = in.readString();
        correo = in.readString();
        profileImageUrl = in.readString();
    }

    public static final Creator<Estudiante> CREATOR = new Creator<Estudiante>() {
        @Override
        public Estudiante createFromParcel(Parcel in) {
            return new Estudiante(in);
        }

        @Override
        public Estudiante[] newArray(int size) {
            return new Estudiante[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeString(nombres);
        parcel.writeString(apellidos);
        parcel.writeString(correo);
        parcel.writeString(profileImageUrl);
    }
}