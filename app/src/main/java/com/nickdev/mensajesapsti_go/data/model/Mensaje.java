package com.nickdev.mensajesapsti_go.data.model;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.SerializedName; // <--- IMPORTANTE

import java.util.ArrayList;
import java.util.List;

public class Mensaje implements Parcelable {

    private int id;
    private String titulo;

    // --- MAPEO CON EL BACKEND ---
    // El backend envía "cuerpo", pero aquí lo llamamos "contenido"
    @SerializedName("cuerpo")
    private String contenido;

    // El backend envía "creadoEn", pero aquí lo llamamos "fechaHora"
    @SerializedName("creadoEn")
    private String fechaHora;

    private List<Adjunto> adjuntos;
    private boolean isSelected = false;

    // Constructores...
    public Mensaje(int id, String titulo, String contenido, String fechaHora, List<Adjunto> adjuntos, boolean isSelected) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaHora = fechaHora;
        this.adjuntos = (adjuntos == null) ? new ArrayList<>() : new ArrayList<>(adjuntos);
        this.isSelected = isSelected;
    }

    public Mensaje(int id, String titulo, String contenido, String fechaHora, List<Adjunto> adjuntos) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaHora = fechaHora;
        this.adjuntos = adjuntos;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public List<Adjunto> getAdjuntos() { return adjuntos; }
    public void setAdjuntos(List<Adjunto> adjuntos) { this.adjuntos = adjuntos; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }

    public int getConteoAdjunto() {
        return adjuntos != null ? adjuntos.size() : 0;
    }

    // Parcelable Implementation
    protected Mensaje(Parcel in) {
        id = in.readInt();
        titulo = in.readString();
        contenido = in.readString();
        fechaHora = in.readString();
        isSelected = in.readByte() != 0;
        adjuntos = in.createTypedArrayList(Adjunto.CREATOR);
    }

    public static final Creator<Mensaje> CREATOR = new Creator<Mensaje>() {
        @Override
        public Mensaje createFromParcel(Parcel in) {
            return new Mensaje(in);
        }

        @Override
        public Mensaje[] newArray(int size) {
            return new Mensaje[size];
        }
    };

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeString(titulo);
        parcel.writeString(contenido);
        parcel.writeString(fechaHora);
        parcel.writeByte((byte) (isSelected ? 1 : 0));
        parcel.writeTypedList(adjuntos);
    }
}