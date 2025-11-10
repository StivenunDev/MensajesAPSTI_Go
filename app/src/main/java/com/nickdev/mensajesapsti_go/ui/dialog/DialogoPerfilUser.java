package com.nickdev.mensajesapsti_go.ui.dialog;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.nickdev.mensajesapsti.databinding.FragmentDialogoPerfilUserBinding; // Usar View Binding
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.ui.activity.Cuenta;
import com.nickdev.mensajesapsti_go.ui.activity.LoginActivity;
import com.nickdev.mensajesapsti_go.ui.activity.Notificacion;
public class DialogoPerfilUser extends DialogFragment {
    private static final String ARG_ESTUDIANTE = "estudiante_object";
    private FragmentDialogoPerfilUserBinding binding;
    private Estudiante estudiante;

    public DialogoPerfilUser() {
        // Required empty public constructor
    }
    public static DialogoPerfilUser newInstance(Estudiante estudiante) {
        DialogoPerfilUser fragment = new DialogoPerfilUser();
        Bundle args = new Bundle();
        args.putParcelable(ARG_ESTUDIANTE, estudiante);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            estudiante = getArguments().getParcelable(ARG_ESTUDIANTE, Estudiante.class);
        }
        // Asegura que el diálogo no tenga título ni fondo (para mostrar solo la CardView)
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDialogoPerfilUserBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupProfileData();
        setupListeners();

        return root;
    }

    private void setupProfileData() {
        if (estudiante != null) {
            binding.tvNombreDPU.setText(estudiante.getFullName());
            binding.tvEmailDPU.setText(estudiante.getCorreo());
            // Nota: La imagen de perfil se carga por defecto con 'usuarioreceptor'
            // En un proyecto real, se usaría una librería de carga de imágenes (como Glide o Picasso)
            // y la URL en 'estudiante.getProfileImageUrl()'
        }
    }

    private void setupListeners() {
        // Botón Cerrar: Cierra el diálogo
        binding.imgbCloseDPU.setOnClickListener(v -> dismiss());

        // Cerrar Sesión: Redirige al Login Activity
        binding.tvLogoutDPU.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            dismiss();
        });

        // Cuenta: Redirige a la actividad de Cuenta
        binding.tvCuentaDPU.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), Cuenta.class);
            // Si necesitas pasar el objeto Estudiante, usa putParcelable aquí
            startActivity(intent);
            dismiss();
        });

        // Notificaciones: Redirige a la actividad de Notificacion
        binding.tvNotificacionesDPU.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), Notificacion.class);
            startActivity(intent);
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}