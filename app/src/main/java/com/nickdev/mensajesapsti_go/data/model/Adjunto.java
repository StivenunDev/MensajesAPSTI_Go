package com.nickdev.mensajesapsti_go.data.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Adjunto implements Parcelable {
    private String nombre;
    private String tipo;
    private String linckDescarga;

    public Adjunto(String name, String type, String downloadLink) {
        this.nombre = name;
        this.tipo = type;
        this.linckDescarga = downloadLink;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getLinckDescarga() {
        return linckDescarga;
    }

    public void setLinckDescarga(String linckDescarga) {
        this.linckDescarga = linckDescarga;
    }

    protected Adjunto(Parcel in) {
        nombre = in.readString();
        tipo = in.readString();
        linckDescarga = in.readString();
    }

    public static final Creator<Adjunto> CREATOR = new Creator<Adjunto>() {
        @Override
        public Adjunto createFromParcel(Parcel in) {
            return new Adjunto(in);
        }

        @Override
        public Adjunto[] newArray(int size) {
            return new Adjunto[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(nombre);
        parcel.writeString(tipo);
        parcel.writeString(linckDescarga);
    }
}