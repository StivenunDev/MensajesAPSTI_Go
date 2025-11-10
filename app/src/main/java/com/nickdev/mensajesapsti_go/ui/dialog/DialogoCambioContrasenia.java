package com.nickdev.mensajesapsti_go.ui.dialog;

import android.os.Bundle;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.nickdev.mensajesapsti.databinding.FragmentDialogoCambioContraseniaBinding; // ViewBinding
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
        // Obtener el ViewModel de la Actividad 'Cuenta' (Shared ViewModel)
        viewModel = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        setStyle(DialogFragment.STYLE_NO_TITLE, 0); // Para diseño de CardView
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDialogoCambioContraseniaBinding.inflate(inflater, container, false);

        // Botón Cerrar
        binding.imgbCloseDCC.setOnClickListener(v -> dismiss());

        // - "presionar el botón de cambiar contraseña para efectuar el cambio"
        binding.btnCambiarContrasenia.setOnClickListener(v -> {
            String oldPass = binding.etContrasenia.getText().toString().trim();
            String newPass = binding.etNewContrasenia.getText().toString().trim();
            String confirmPass = binding.etConfirmNewC.getText().toString().trim();

            // Llama al método del ViewModel para ejecutar la lógica
            viewModel.changePassword(oldPass, newPass, confirmPass);
            dismiss(); // Cierra el diálogo (el Toast se mostrará en la Actividad)
        });

        return binding.getRoot();
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}