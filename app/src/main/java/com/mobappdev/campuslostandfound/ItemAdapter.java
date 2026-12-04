package com.mobappdev.campuslostandfound;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private List<Item> itemList;
    private final OnItemClickListener listener;

    public ItemAdapter(List<Item> itemList, OnItemClickListener listener) {
        this.itemList = itemList != null ? itemList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Item> newList) {
        this.itemList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = itemList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivItemThumbnail;
        private final TextView tvItemTitle, tvItemCategory, tvItemDate, tvReportTypeBadge, tvStatusBadge;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItemThumbnail = itemView.findViewById(R.id.ivItemThumbnail);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvReportTypeBadge = itemView.findViewById(R.id.tvReportTypeBadge);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
        }

        public void bind(Item item, OnItemClickListener listener) {
            tvItemTitle.setText(item.getItemName());
            tvItemCategory.setText(item.getCategory() + " • " + item.getLocation());

            if (item.getCreatedAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                tvItemDate.setText("Reported " + sdf.format(item.getCreatedAt().toDate()));
            } else {
                tvItemDate.setText("Reported recently");
            }

            // Report Type Badge (LOST / FOUND)
            String type = item.getReportType() != null ? item.getReportType().toUpperCase() : "LOST";
            tvReportTypeBadge.setText(type);
            int typeColor = "LOST".equals(type) ?
                    ContextCompat.getColor(itemView.getContext(), R.color.status_lost) :
                    ContextCompat.getColor(itemView.getContext(), R.color.status_found);
            setBadgeColor(tvReportTypeBadge, typeColor);

            // Status Badge (ACTIVE, CLAIMED, RETURNED, CLOSED)
            String status = item.getStatus() != null ? item.getStatus().toUpperCase() : "ACTIVE";
            tvStatusBadge.setText(status);
            int statusColor;
            switch (status) {
                case "CLAIMED":
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.status_claimed);
                    break;
                case "RETURNED":
                case "CLOSED":
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.text_secondary);
                    break;
                case "ACTIVE":
                default:
                    statusColor = ContextCompat.getColor(itemView.getContext(), R.color.status_active);
                    break;
            }
            setBadgeColor(tvStatusBadge, statusColor);

            // Load Image with Base64 Decoding or Glide
            if (!TextUtils.isEmpty(item.getImageUrl())) {
                String imgData = item.getImageUrl();
                if (imgData.startsWith("http://") || imgData.startsWith("https://")) {
                    Glide.with(itemView.getContext())
                            .load(imgData)
                            .placeholder(R.drawable.ic_launcher_foreground)
                            .error(R.drawable.ic_launcher_foreground)
                            .centerCrop()
                            .into(ivItemThumbnail);
                } else {
                    try {
                        byte[] decodedBytes = Base64.decode(imgData, Base64.DEFAULT);
                        Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        if (bitmap != null) {
                            ivItemThumbnail.setImageBitmap(bitmap);
                        } else {
                            ivItemThumbnail.setImageResource(R.drawable.ic_launcher_foreground);
                        }
                    } catch (Exception e) {
                        ivItemThumbnail.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                }
            } else {
                ivItemThumbnail.setImageResource(R.drawable.ic_launcher_foreground);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }

        private void setBadgeColor(TextView textView, int color) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setCornerRadius(12f);
            drawable.setColor(color);
            textView.setBackground(drawable);
        }
    }
}