package com.nickdev.mensajesapsti_go.ui.dialog;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.databinding.FragmentDialogoCambioContraseniaBinding;
import com.nickdev.mensajesapsti_go.ui.viewmodel.CuentaViewModel;

public class DialogoCambioContrasenia extends DialogFragment {

    private FragmentDialogoCambioContraseniaBinding binding;
    private CuentaViewModel viewModel;

    public DialogoCambioContrasenia() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Compartir ViewModel con la Activity padre
        viewModel = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDialogoCambioContraseniaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Botón Cerrar
        binding.imgbCloseDCC.setOnClickListener(v -> dismiss());

        // 2. Botón Cambiar Contraseña
        binding.btnCambiarContrasenia.setOnClickListener(v -> intentarCambiarContrasenia());

        // 3. Observar resultados del ViewModel
        setupObservers();
    }

    private void intentarCambiarContrasenia() {
        String oldPass = binding.etContrasenia.getText().toString().trim();
        String newPass = binding.etNewContrasenia.getText().toString().trim();
        String confirmPass = binding.etConfirmNewC.getText().toString().trim();

        // Validaciones locales rápidas
        if (TextUtils.isEmpty(oldPass)) {
            binding.etContrasenia.setError("Ingresa tu contraseña actual");
            return;
        }
        if (TextUtils.isEmpty(newPass)) {
            binding.etNewContrasenia.setError("Ingresa la nueva contraseña");
            return;
        }
        if (newPass.length() < 6) { // Ejemplo de validación
            binding.etNewContrasenia.setError("Mínimo 6 caracteres");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            binding.etConfirmNewC.setError("Las contraseñas no coinciden");
            return;
        }

        // Llamar al ViewModel solo si pasa las validaciones visuales
        // NOTA: No cerramos el diálogo aquí (no dismiss), esperamos al observer.
        viewModel.changePassword(oldPass, newPass);
    }

    private void setupObservers() {
        // Observar estado de carga (opcional: deshabilitar botón)
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnCambiarContrasenia.setEnabled(!isLoading);
            binding.btnCambiarContrasenia.setText(isLoading ? "Cargando..." : "Cambiar Contraseña");
        });

        // Observar MENSAJES de éxito o error
        viewModel.getPasswordMessage().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                if (mensaje.contains("éxito") || mensaje.contains("exitosa")) {
                    Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
                    dismiss(); // ¡AQUÍ SÍ CERRAMOS! Porque fue exitoso
                    viewModel.clearPasswordMessage(); // Limpiar para la próxima
                } else {
                    // Si es error, lo mostramos pero NO cerramos
                    binding.etContrasenia.setError(mensaje); // Asumimos que suele ser error de la contraseña actual
                    Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}