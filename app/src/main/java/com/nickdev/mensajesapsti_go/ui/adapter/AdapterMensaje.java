package com.nickdev.mensajesapsti_go.ui.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti.databinding.ItemMensajeBinding;

import java.util.ArrayList;
import java.util.List;

public class AdapterMensaje extends RecyclerView.Adapter<AdapterMensaje.MessageViewHolder> {

    private List<Mensaje> messageList;
    private final OnMessageClickListener listener;
    private Context context;

    private boolean isSelectionMode = false;

    // Interfaz para manejar clicks
    public interface OnMessageClickListener {
        void onMessageClick(Mensaje message);
        void onMessageLongClick(Mensaje message);
    }

    public AdapterMensaje(List<Mensaje> messageList, OnMessageClickListener listener) {
        this.messageList = messageList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        this.context = parent.getContext();
        ItemMensajeBinding binding = ItemMensajeBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
        );
        return new MessageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Mensaje message = messageList.get(position);
        holder.bind(message);
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // --- Lógica del Adaptador ---

    public void updateList(List<Mensaje> newList) {
        messageList = newList;
        notifyDataSetChanged();
    }

    public void setSelectionMode(boolean mode) {
        isSelectionMode = mode;
        if (!mode) {
            // Si salimos del modo selección, deseleccionamos todo
            for (Mensaje msg : messageList) {
                msg.setSelected(false);
            }
        }
        notifyDataSetChanged();
    }

    public List<Mensaje> getSelectedMessages() {
        List<Mensaje> selected = new ArrayList<>();
        for (Mensaje msg : messageList) {
            if (msg.isSelected()) {
                selected.add(msg);
            }
        }
        return selected;
    }

    // --- ViewHolder Interno ---

    class MessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemMensajeBinding binding;

        public MessageViewHolder(ItemMensajeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(final Mensaje mensaje) {
            binding.tvFechaIM.setText(mensaje.getFechaHora());
            binding.tvTituloIM.setText(mensaje.getTitulo());

            // - "en la parte inferior un contador de archivos"
            int attachmentCount = mensaje.getConteoAdjunto();
            if (attachmentCount > 0) {
                binding.llyAttachments.setVisibility(View.VISIBLE);
                binding.tvAttachmentCount.setText(attachmentCount + (attachmentCount == 1 ? " Archivo" : " Archivos"));
                // (Lógica de íconos iría aquí)
            } else {
                binding.llyAttachments.setVisibility(View.GONE);
            }

            // Lógica del modo selección
            if (isSelectionMode) {
                binding.cbIM.setVisibility(View.VISIBLE);
                binding.cbIM.setChecked(mensaje.isSelected());
            } else {
                binding.cbIM.setVisibility(View.GONE);
                mensaje.setSelected(false);
            }

            // Cambiar fondo si está seleccionado
            if (mensaje.isSelected()) {
                binding.ItemMensaje.setCardBackgroundColor(context.getColor(R.color.login_form_background));
            } else {
                binding.ItemMensaje.setCardBackgroundColor(context.getColor(android.R.color.transparent));
            }

            // --- Listeners ---

            // Click normal
            binding.getRoot().setOnClickListener(v -> {
                if (isSelectionMode) {
                    // Si estamos en modo selección, el click alterna el checkbox
                    mensaje.setSelected(!mensaje.isSelected());
                    notifyItemChanged(getAdapterPosition());
                } else {
                    // Si no, abre el detalle
                    listener.onMessageClick(mensaje);
                }
            });

            // Long click (activa el modo selección)
            binding.getRoot().setOnLongClickListener(v -> {
                if (!isSelectionMode) {
                    listener.onMessageLongClick(mensaje);
                    return true;
                }
                return false;
            });

            // Click en el Checkbox (también alterna la selección)
            binding.cbIM.setOnClickListener(v -> {
                mensaje.setSelected(binding.cbIM.isChecked());
                notifyItemChanged(getAdapterPosition());
            });
        }
    }
}