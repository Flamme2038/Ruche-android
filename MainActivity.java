package com.ruche.android;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Enveloppe Android pour le prototype Ruche (version HTML/JS, dossier assets/www).
 * Ne contient aucune logique de jeu : toute la logique reste dans ruche.html,
 * identique à la version navigateur, afin de ne pas dupliquer le code du jeu.
 */
public class MainActivity extends AppCompatActivity {

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);      // requis pour localStorage (sauvegarde du jeu)
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        // Bouton retour Android : on laisse d'abord le jeu gérer son propre "retour"
        // (fermer un panneau ouvert, annuler une sélection/un déplacement en cours)
        // avant de quitter l'application.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                webView.evaluateJavascript(
                        "(function(){"
                        + "if (typeof infoPos !== 'undefined' && infoPos) { closePanel(); return true; }"
                        + "if (typeof moveFrom !== 'undefined' && moveFrom) { moveFrom=null; render(); return true; }"
                        + "if (typeof selectedType !== 'undefined' && selectedType) { cancelAll(); return true; }"
                        + "return false;"
                        + "})();",
                        (ValueCallback<String>) value -> {
                            if ("true".equals(value)) {
                                return; // le jeu a consommé le retour : on ne quitte pas
                            }
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                );
            }
        });

        webView.loadUrl("file:///android_asset/www/ruche.html");
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyImmersiveMode();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
    }

    /** Plein écran sans barre de statut ni barre de navigation, réapparaissant au balayage. */
    private void applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            //noinspection deprecation
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    protected void onPause() {
        // Le jeu sauvegarde déjà sur 'pagehide' et toutes les 15s (localStorage),
        // ceci force un dernier point de sauvegarde avant la mise en arrière-plan.
        webView.evaluateJavascript("(function(){ if (typeof save==='function') save(); })();", null);
        super.onPause();
    }
}
