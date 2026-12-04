package com.example.booksapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;

public class itemAdapter extends RecyclerView.Adapter<itemAdapter.Viewholder> {

    public interface Listener {
        void onBookClick(ItemData book);
    }

    private final ArrayList<ItemData> values;
    private final LayoutInflater inflater;
    private final Listener listener;

    public itemAdapter(Context context, ArrayList<ItemData> values, Listener listener) {
        this.values = values;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_list, parent, false);
        return new Viewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Viewholder holder, int position) {
        ItemData data = values.get(position);
        holder.tittletext.setText(data.itemtitle);
        holder.authortext.setText(data.itemAuthor);

        String meta = data.getMeta();
        holder.metatext.setText(meta);
        holder.metatext.setVisibility(meta.isEmpty() ? View.GONE : View.VISIBLE);

        Context ctx = holder.itemView.getContext();
        if (data.itemImage != null && !data.itemImage.isEmpty()) {
            Glide.with(ctx)
                    .load(new File(data.itemImage))
                    .placeholder(R.drawable.bg_cover_placeholder)
                    .error(R.drawable.bg_cover_placeholder)
                    .into(holder.imgCover);
        } else {
            Glide.with(ctx).clear(holder.imgCover);
            holder.imgCover.setImageResource(R.drawable.bg_cover_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onBookClick(values.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return values.size();
    }

    public static class Viewholder extends RecyclerView.ViewHolder {
        final TextView tittletext;
        final TextView authortext;
        final TextView metatext;
        final ImageView imgCover;

        public Viewholder(@NonNull View itemView) {
            super(itemView);
            tittletext = itemView.findViewById(R.id.text1);
            authortext = itemView.findViewById(R.id.text2);
            metatext = itemView.findViewById(R.id.text3);
            imgCover = itemView.findViewById(R.id.img_cover);
        }
    }
}
