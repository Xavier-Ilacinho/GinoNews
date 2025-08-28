package com.example.ginxav;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


public class NewsDetalhesActivity extends AppCompatActivity {

    private WebView webViewNewsDetail;
    private ProgressBar progressBarDetail;
    private Toolbar toolbarDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news_detalhes);

        toolbarDetail = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbarDetail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // O título será definido abaixo com base no intent
        }

        webViewNewsDetail = findViewById(R.id.webView_news_detail);
        progressBarDetail = findViewById(R.id.progressBar_detail);

        String newsUrl = getIntent().getStringExtra("news_url");
        String newsTitle = getIntent().getStringExtra("news_title");

        if (newsTitle != null && !newsTitle.isEmpty()) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(newsTitle);
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Notícia"); // Título padrão
            }
        }

        if (newsUrl != null && !newsUrl.isEmpty()) {
            webViewNewsDetail.getSettings().setJavaScriptEnabled(true); // Habilita JavaScript
            webViewNewsDetail.getSettings().setDomStorageEnabled(true); // Habilita DOM Storage API, útil para algumas páginas
            webViewNewsDetail.getSettings().setLoadWithOverviewMode(true); // Carrega o WebView com a largura da tela
            webViewNewsDetail.getSettings().setUseWideViewPort(true); // Permite zoom e viewport mais amplo

            webViewNewsDetail.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    super.onPageStarted(view, url, favicon);
                    progressBarDetail.setVisibility(View.VISIBLE);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    progressBarDetail.setVisibility(View.GONE);
                    // Opcional: Atualizar o título da Toolbar com o título da página web, se desejar
                    // if (getSupportActionBar() != null && view.getTitle() != null && !view.getTitle().isEmpty()) {
                    //    getSupportActionBar().setTitle(view.getTitle());
                    // }
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    // Para garantir que todos os links abram no WebView e não no navegador externo
                    view.loadUrl(url);
                    return true; // Indica que o WebView lidou com a URL
                }
            });

            // O WebChromeClient pode ser útil para diálogos JS, favicons, etc., mas não é estritamente necessário para o progresso aqui.
            // Se precisar de funcionalidades avançadas do navegador (como alertas JS), você pode adicionar:
            // webViewNewsDetail.setWebChromeClient(new WebChromeClient());

            webViewNewsDetail.loadUrl(newsUrl);
        } else {
            progressBarDetail.setVisibility(View.GONE);
            // Mostrar uma mensagem de erro ou carregar uma página local de erro
            String htmlData = "<html><body><h1>Erro</h1><p>Não foi possível carregar a notícia. URL não encontrada.</p></body></html>";
            webViewNewsDetail.loadDataWithBaseURL(null, htmlData, "text/html", "UTF-8", null);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Este bloco trata o clique no botão "voltar" da Toolbar
            finish(); // Fecha a activity e retorna à anterior
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Se o WebView puder voltar no seu histórico de páginas, faça isso
        if (webViewNewsDetail != null && webViewNewsDetail.canGoBack()) {
            webViewNewsDetail.goBack();
        } else {
            // Caso contrário, use o comportamento padrão do botão "voltar" (que geralmente fecha a Activity)
            super.onBackPressed();
        }
    }
}
