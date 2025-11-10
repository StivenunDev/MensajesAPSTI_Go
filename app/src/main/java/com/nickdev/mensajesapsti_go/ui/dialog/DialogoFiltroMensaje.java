package com.nickdev.mensajesapsti_go.ui.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment; // Importar DialogFragment
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.databinding.FragmentDialogoFiltroMensajeBinding; // Importar ViewBinding
import com.nickdev.mensajesapsti_go.ui.viewmodel.MainViewModel;
import com.nickdev.mensajesapsti.R;


public class DialogoFiltroMensaje extends DialogFragment {
    private FragmentDialogoFiltroMensajeBinding binding;
    private MainViewModel mainViewModel;


    public DialogoFiltroMensaje() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Obtener el ViewModel compartido de la MainActivity
        // Esto permite que el diálogo se comunique con el ViewModel de la actividad
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        // 2. Aplicar estilo para que se muestre como un diálogo (sin título, fondo transparente)
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDialogoFiltroMensajeBinding.inflate(inflater, container, false);

        // 3. Configurar listeners
        // - "por el momento permetira mostrar todos los mensajes"
        binding.btnFiltrarTodo.setOnClickListener(v -> {

            // 4. Llama al ViewModel para que recargue la lista completa de mensajes
            // (El método loadMessages() actualmente resetea la lista con los datos de prueba)
            mainViewModel.loadMessages();

            // 5. Cierra el diálogo
            dismiss();
        });

        // (Aquí se añadirían los listeners para los filtros de carrera y ciclo en el futuro)

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Limpiar la referencia al binding
        binding = null;
    }
}