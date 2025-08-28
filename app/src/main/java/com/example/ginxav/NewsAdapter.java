package com.example.ginxav;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private Context context;
    private List<NewsArticle> newsArticleList;

    public NewsAdapter(Context context, List<NewsArticle> newsArticleList) {
        this.context = context;
        this.newsArticleList = newsArticleList;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.news_card_item, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        NewsArticle article = newsArticleList.get(position);

        holder.tvTitle.setText(article.getTitle());
        holder.tvDescription.setText(article.getDescription());
        holder.tvDate.setText(article.getPublishedAt());

        // Carregar a imagem usando Glide
        Glide.with(context)
                .load(article.getImageUrl())
                .placeholder(R.drawable.placeholder_image) // Substitua pela sua imagem
                .error(R.drawable.error_image) // Substitua pela sua imagem de erro
                .into(holder.ivImage);

        // Ao clicar, abre a NewsDetalhesActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NewsDetalhesActivity.class);
            intent.putExtra("news_url", article.getNewsUrl());
            intent.putExtra("news_title", article.getTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return newsArticleList.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvDescription, tvDate;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.image_news);
            tvTitle = itemView.findViewById(R.id.text_title);
            tvDescription = itemView.findViewById(R.id.text_description);
            tvDate = itemView.findViewById(R.id.text_date);
        }
    }
}
