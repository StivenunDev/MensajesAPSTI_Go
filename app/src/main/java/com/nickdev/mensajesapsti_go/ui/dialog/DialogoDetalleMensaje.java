package com.nickdev.mensajesapsti_go.ui.dialog;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.nickdev.mensajesapsti_go.data.model.Adjunto;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti.databinding.FragmentDialogoDetalleMensajeBinding;


public class DialogoDetalleMensaje extends DialogFragment {
    private static final String ARG_MESSAGE = "message_object";
    private Mensaje mensaje;
    private FragmentDialogoDetalleMensajeBinding binding;

    public DialogoDetalleMensaje() {
        // Required empty public constructor
    }

    public static DialogoDetalleMensaje newInstance(Mensaje mensaje) {
        DialogoDetalleMensaje fragment = new DialogoDetalleMensaje();
        Bundle args = new Bundle();
        // Usamos Parcelable para pasar el objeto
        args.putParcelable(ARG_MESSAGE, mensaje);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            // Recibimos el objeto Message (Parcelable)
            mensaje = (Mensaje) getArguments().getParcelable(ARG_MESSAGE);
        }
        // Estilo para que se muestre como un diálogo (sin título, fondo transparente)
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentDialogoDetalleMensajeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        if (mensaje != null) {
            // 1. Llenar datos básicos del mensaje
            binding.tvFechaHora.setText(mensaje.getFechaHora()); //
            binding.tvTituloMensaje.setText(mensaje.getTitulo()); //
            binding.tvContenidoMensaje.setText(mensaje.getContenido()); //

            // 2. Lógica del contador de archivos
            int count = mensaje.getConteoAdjunto();
            binding.tvContadorArchivos.setText(count + (count == 1 ? " Archivo" : " Archivos")); //

            // 3. Lógica para listar los archivos adjuntos
            if (count > 0) {
                // Aseguramos que el contenedor esté visible
                binding.llyListaAdjuntos.setVisibility(View.VISIBLE);
                // Limpiamos vistas previas (por si acaso)
                binding.llyListaAdjuntos.removeAllViews();

                // Obtenemos el LayoutInflater para inflar los items
                LayoutInflater layoutInflater = (LayoutInflater) requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);

                for (Adjunto adjunto : mensaje.getAdjuntos()) {
                    // Inflamos el layout 'item_attachment.xml'
                    View attachmentView = layoutInflater.inflate(R.layout.item_adjuntos, binding.llyListaAdjuntos, false);

                    TextView tvName = attachmentView.findViewById(R.id.tvNombreAdjunto);
                    ImageView imgIcon = attachmentView.findViewById(R.id.imgIconoAdjunto);

                    // - "un textview que contendrá el nombre con el tipo de archivo"
                    tvName.setText(adjunto.getNombre());

                    // - "además con un icono del tipo de archivo"
                    // (Simulación de ícono: Aquí deberías tener una lógica para cambiar el ícono basado en 'attachment.getContentType()')
                    // Usamos 'ic_key' como placeholder por ahora
                    imgIcon.setImageResource(R.drawable.ic_key);

                    // - "al ser precionado permitirá descargarlo"
                    attachmentView.setOnClickListener(v -> {
                        Toast.makeText(getContext(), "Iniciando descarga de: " + adjunto.getNombre(), Toast.LENGTH_SHORT).show();

                        // Lógica real de descarga: Abrir el link en un navegador
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(adjunto.getLinckDescarga()));
                            startActivity(browserIntent);
                        } catch (Exception e) {
                            Toast.makeText(getContext(), "No se puede abrir el enlace.", Toast.LENGTH_SHORT).show();
                        }
                    });

                    // Añadimos la vista inflada al LinearLayout
                    binding.llyListaAdjuntos.addView(attachmentView);
                }
            } else {
                // Si no hay adjuntos, ocultamos la lista
                binding.llyListaAdjuntos.setVisibility(View.GONE);
            }
        }

        // 4. Botón de cerrar el diálogo
        binding.imgbCloseDPU.setOnClickListener(v -> dismiss());

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Limpiar la referencia al binding para evitar memory leaks
        binding = null;
    }


}