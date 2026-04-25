package com.example.businessanalyticsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Sale;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    public interface OnSaleDeleteListener {
        void onDelete(Sale sale);
    }

    private List<Sale> saleList;
    private OnSaleDeleteListener deleteListener;

    public SaleAdapter(List<Sale> saleList, OnSaleDeleteListener deleteListener) {
        this.saleList = saleList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale sale = saleList.get(position);
        holder.tvProductName.setText(sale.getProductName());
        holder.tvAmount.setText(String.format(Locale.getDefault(), "$%.2f", sale.getTotalAmount()));
        holder.tvQuantity.setText("Qty: " + sale.getQuantity());
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(sale.getTimestamp())));

        holder.itemView.setOnLongClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(sale);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return saleList.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvAmount, tvDate, tvQuantity;

        public SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvItemProductName);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvQuantity = itemView.findViewById(R.id.tvItemQuantity);
        }
    }
}
