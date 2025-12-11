package com.nickdev.mensajesapsti_go.ui.dialog;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import com.bumptech.glide.Glide;
import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti.databinding.FragmentDialogoPerfilUserBinding;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.ui.activity.Cuenta;
import com.nickdev.mensajesapsti_go.ui.activity.LoginActivity;
import com.nickdev.mensajesapsti_go.ui.activity.Notificacion;

public class DialogoPerfilUser extends DialogFragment {

    private static final String ARG_ESTUDIANTE = "estudiante_object";
    private FragmentDialogoPerfilUserBinding binding;
    private Estudiante estudiante;

    public DialogoPerfilUser() { /* Required empty constructor */ }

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
            estudiante = getArguments().getParcelable(ARG_ESTUDIANTE);
        }

        setStyle(STYLE_NO_TITLE, 0);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentDialogoPerfilUserBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Asegurar ventana transparente (también se repite en onStart)
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                // Usamos nombres totalmente cualificados para evitar posibles problemas de import
                float blurRadius = 24f;
                android.graphics.RenderEffect blurEffect =
                        android.graphics.RenderEffect.createBlurEffect(
                                blurRadius, blurRadius, android.graphics.Shader.TileMode.CLAMP
                        );

            } catch (Throwable t) {
                // Si algo falla no queremos romper el diálogo; loguea si necesitas.
                t.printStackTrace();
            }
        }

        setupProfileData();
        setupListeners();

        return root;
    }

    @Override
    public void onStart() {
        super.onStart();

        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // eliminar padding por defecto de la ventana
            View decorView = getDialog().getWindow().getDecorView();
            if (decorView != null) decorView.setPadding(0, 0, 0, 0);

            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = getResources().getDimensionPixelSize(R.dimen.dialog_width);
            params.gravity = Gravity.TOP;
            params.y = getResources().getDimensionPixelSize(R.dimen.dialog_margin_top);
            getDialog().getWindow().setAttributes(params);
        }
    }

    private void setupProfileData() {
        if (estudiante != null ) {
            binding.tvNombreDPU.setText(estudiante.getFullName());
            binding.tvEmailDPU.setText(estudiante.getCorreo());
            String urlFoto = estudiante.getProfileImageUrl();

            if (urlFoto != null && !urlFoto.startsWith("http")) {
                urlFoto = "http://192.168.1.40:3000/" + urlFoto;
            }

            if (urlFoto != null && !urlFoto.isEmpty()) {
                Glide.with(this)
                        .load(urlFoto)
                        .placeholder(R.drawable.usuarioreceptor) // Mientras carga
                        .error(R.drawable.usuarioreceptor)       // Si falla
                        .fallback(R.drawable.usuarioreceptor)    // Si es null
                        .into(binding.imgImagenPerfilDPU);
            } else {
                // Si no tiene foto, poner la genérica
                binding.imgImagenPerfilDPU.setImageResource(R.drawable.usuarioreceptor);
            }
        }
    }

    private void setupListeners() {
        if (binding == null) return;

        binding.imgbCloseDPU.setOnClickListener(v -> dismiss());

        binding.tvLogoutDPU.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            dismiss();
        });

        binding.tvCuentaDPU.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), Cuenta.class));
            dismiss();
        });

        binding.tvNotificacionesDPU.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), Notificacion.class));
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
